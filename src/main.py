import os
import json
from aiogram.types import Update
from aiogram import Bot, Dispatcher, F
from aiogram.types import Message
from google import genai
from google.genai import types

BOT_TOKEN = os.getenv('BOT_TOKEN')
GOOGLE_API_KEY = os.getenv('GOOGLE_API_KEY')
# Берем URL воркера, но УБИРАЕМ https:// и слеши на конце
# Гугловскому SDK нужен только хост: twilight-mountain-11bd.sredabkru.workers.dev
CLOUDFLARE_WORKER_URL = os.getenv('CLOUDFLARE_WORKER_URL', '').replace('https://', '').rstrip('/')

bot = Bot(token=BOT_TOKEN)
dp = Dispatcher()

# Инициализируем клиент Google с кастомным endpoint (твоим воркером)
client = genai.Client(
    api_key=GOOGLE_API_KEY,
    http_options={'api_version': 'v1beta'},
    client_options=types.ClientOptions(
        # SDK само подставит https:// и правильные пути к этой строке
        api_endpoint=CLOUDFLARE_WORKER_URL
    )
)

user_chats = {}

async def ask_gemini(user_id: int, text: str) -> str:
    """Отправляет запрос в нейросеть с учетом истории диалога"""

    # Если истории нет — создаем новую
    if user_id not in user_chats:
        user_chats[user_id] = []

    # Добавляем новое сообщение пользователя
    user_chats[user_id].append({"role": "user", "parts": [{"text": text}]})

    # Оставляем только последние 20 сообщений
    if len(user_chats[user_id]) > 20:
        user_chats[user_id] = user_chats[user_id][-20:]

    # Запрос к Гуглу (полетит через твой воркер)
    response = await client.aio.models.generate_content(
        model='gemini-2.5-flash-lite',
        contents=user_chats[user_id],
        config=types.GenerateContentConfig(
            system_instruction="Ты добрый и вежливый бот-помощник."
        )
    )

    bot_reply = response.text

    # Сохраняем ответ бота
    user_chats[user_id].append({"role": "model", "parts": [{"text": bot_reply}]})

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
        print(f"❌ Ошибка нейросети: {str(e)}")
        await message.answer("⚠️ Произошла ошибка при обращении к мозгам. Попробуй чуть позже.")


# --- Точка входа для Яндекс Облака ---
async def handler(event: dict, context):
    body = event.get("body")
    if not body:
        return {"statusCode": 200, "body": "OK"}

    update = Update.model_validate(json.loads(body))
    await dp.feed_update(bot, update)
    return {"statusCode": 200, "body": "OK"}