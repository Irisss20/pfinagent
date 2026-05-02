import os
import json
from aiogram.types import Update
from aiogram import Bot, Dispatcher, F
from aiogram.filters import CommandStart
from aiogram.types import Message
from openai import AsyncOpenAI

# Читаем токены (пайплайн Яндекса сам их подставит)
BOT_TOKEN = os.getenv('BOT_TOKEN')
CLOUDFLARE_WORKER_URL = os.getenv('CLOUDFLARE_WORKER_URL', '')
GEMINI_API_KEY = os.getenv('GOOGLE_API_KEY', '') # У Cloudflare ключи передаются так же

bot = Bot(token=BOT_TOKEN)
dp = Dispatcher()

# Инициализируем клиент OpenAI, но направляем его в твой Cloudflare Worker
client = AsyncOpenAI(
    base_url=CLOUDFLARE_WORKER_URL, # Твой https://worker-name.username.workers.dev/v1
    api_key=GEMINI_API_KEY,
)

# Пока оставляем словарь в памяти для тестов.
# Позже переделаем на PostgreSQL
user_chats = {}

async def ask_gemini(user_id: int, text: str) -> str:
    """Отправляет запрос в нейросеть с учетом истории диалога"""

    # Если истории нет — создаем новую с системным промптом
    if user_id not in user_chats:
        user_chats[user_id] = [
            {"role": "system", "content": "Ты добрый и вежливый бот-помощник."}
        ]

    # Добавляем новое сообщение пользователя в историю
    user_chats[user_id].append({"role": "user", "content": text})

    # Оставляем только последние 20 сообщений, чтобы не переполнять контекст
    if len(user_chats[user_id]) > 21:
        # Сохраняем системный промпт (индекс 0), и берем последние 20
        user_chats[user_id] = [user_chats[user_id][0]] + user_chats[user_id][-20:]

    # Стучимся в Cloudflare Worker
    response = await client.chat.completions.create(
        model="gemini-2.5-flash-lite", # Модель гугла
        messages=user_chats[user_id],
        temperature=0.7
    )

    bot_reply = response.choices[0].message.content

    # Сохраняем ответ бота в историю
    user_chats[user_id].append({"role": "assistant", "content": bot_reply})

    return bot_reply


@dp.message(CommandStart())
async def handle_start(message: Message):
    await message.answer("Привет! Я добрый бот на базе Gemini. Напиши мне что-нибудь!")

@dp.message(F.photo)
async def handle_photo(message: Message):
    await message.answer("ОГО фото! Но пока я умею читать только текст.")

@dp.message(F.text)
async def handle_messages(message: Message):
    user_id = message.from_user.id
    text = message.text

    await bot.send_chat_action(chat_id=message.chat.id, action="typing")

    try:
        reply = await ask_gemini(user_id, text)
        await message.answer(reply)

    except Exception as e:
        error_msg = str(e)
        print(f"❌ Ошибка нейросети: {error_msg}")
        await message.answer("⚠️ Произошла ошибка при обращении к мозгам. Попробуй чуть позже.")


# === Точка входа для Yandex Cloud Functions ===
async def handler(event: dict, context):
    body = event.get("body")
    if not body:
        return {"statusCode": 200, "body": "OK"}

    update_data = json.loads(body)
    update = Update.model_validate(update_data)

    await dp.feed_update(bot, update)

    return {"statusCode": 200, "body": "OK"}