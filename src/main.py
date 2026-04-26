import asyncio
import json
import os

from aiogram import Bot, Dispatcher, types
from aiogram.filters import Command
from aiogram.types import Message
from dotenv import load_dotenv
load_dotenv()
BOT_TOKEN =os.getenv('BOT_TOKEN')

bot = Bot(token=BOT_TOKEN)
dp = Dispatcher()

@dp.message(Command("start"))
async def handle_start(message: Message):
    await message.answer("Салам!")


async def main():
    await dp.start_polling(bot)

async def _process(event):
    if event.get("body"):
        update_data = json.loads(event["body"])
        update = types.Update(**update_data)
        await dp.feed_update(bot, update)

def handler(event, context):
    asyncio.run(_process(event))
    return {"statusCode": 200, "body": "ok"}
if __name__=='__main__':
    asyncio.run(main())