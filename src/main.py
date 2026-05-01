import asyncio
import json
import os

from aiogram import Bot, Dispatcher
from aiogram.filters import Command
from aiogram.types import Message, Update
from aiogram import F

from dotenv import load_dotenv
load_dotenv()
BOT_TOKEN =os.getenv('BOT_TOKEN')

bot = Bot(token="8516330246:AAHEnHjtcI8MNYeTzHKkHDERVhgGyyvCjOE")
dp = Dispatcher()

@dp.message(F.photo)
async def handle_start(message: Message):
    await message.answer("ОГО фото, вот бы еще узнать что там!")

@dp.message(F.text)
async def handle_messages(message: Message):
    text = message.text.lower()
    if text == "как ты" or text == "как ты?":
        await message.answer("норм, сам че?")
    if text == "тоже":
        await message.answer("аа, базар жок")


async def main():
    await dp.start_polling(bot)

async def handler(event:dict, context):
    body: str = event["body"]
    update_data = json.loads(body)
    await dp.feed_update(
        bot,
        Update.model_validate(update_data)
    )
    return {"statusCode":200, "body":""}

if __name__=='__main__':
    asyncio.run(main())