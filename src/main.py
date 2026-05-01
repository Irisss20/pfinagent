import asyncio
import os
# from dotenv import load_dotenv
import json
from aiogram.types import Update
from aiogram import Bot, Dispatcher, F
from aiogram.filters import CommandStart
from aiogram.types import Message
from google import genai
from google.genai import types

# load_dotenv()
BOT_TOKEN = os.getenv('BOT_TOKEN')

bot = Bot(token=BOT_TOKEN)
dp = Dispatcher()

client = genai.Client()

user_chats = {}

async def get_or_create_chat(user_id: int):
    if user_id not in user_chats:
        user_chats[user_id] = client.aio.chats.create(
            model="gemini-2.5-flash-lite",
            config=types.GenerateContentConfig(
                system_instruction="Будь добрее"
            )
        )
    return user_chats[user_id]

@dp.message(CommandStart())
async def handle_start(message: Message):
    await message.answer("Привет! Я добрый бот на базе Gemini. Напиши мне что-нибудь!")

@dp.message(F.photo)
async def handle_photo(message: Message):
    await message.answer("ОГО фото, вот бы еще узнать что там! (Но пока я умею читать только текст)")

@dp.message(F.text)
async def handle_messages(message: Message):
    user_id = message.from_user.id
    text = message.text

    await bot.send_chat_action(chat_id=message.chat.id, action="typing")

    try:
        chat = await get_or_create_chat(user_id)
        response = await chat.send_message(text)
        await message.answer(response.text)

    except Exception as e:
        await message.answer("Произошла ошибка при обращении к нейросети. Попробуй позже.")
        print(f"Ошибка Gemini: {e}")

async def handler(event: dict, context):
    body = event.get("body")
    if not body:
        return {"statusCode": 200, "body": "OK"}

    update_data = json.loads(body)
    update = Update.model_validate(update_data)

    # Скармливаем апдейт диспатчеру aiogram
    await dp.feed_update(bot, update)

    return {"statusCode": 200, "body": "OK"}

if __name__ == '__main__':
    asyncio.run(main())