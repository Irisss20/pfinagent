Удалите .env из индекса (но оставьте на компьютере):
bash
git rm --cached .env
Use code with caution.
Создайте файл .gitignore:
В папке проекта создайте текстовый файл с названием .gitignore и просто напишите внутри одну строку:
text
.env
Use code with caution.
Закоммитьте изменения:
bash
git add .gitignore
git commit -m "Add gitignore and remove env from tracking"
Use code with caution.
Что делать, если .env уже попал в облако (в прошлых пушах):
Если вы уже сделали push с этим файлом, токен считается скомпрометированным.
Сделайте Force Push после удаления файла из индекса (как обсуждали выше).
Обязательно перевыпустите токен бота в BotFather и замените его в своем локальном .env, так как в истории Git старый токен всё равно может остаться. [1]
Для удобства других разработчиков обычно создают файл .env.example с названиями переменных, но без самих значений, и его как раз пушат в репо. [1]
Хотите, подскажу, как быстро создать .gitignore через терминал?





мне кидает апстрим постоянно
Если Git постоянно просит указать upstream, значит, связь между вашей локальной веткой и удаленной на сервере не зафиксировалась.
Чтобы Git раз и навсегда запомнил, куда отправлять ветку main, выполните:
bash
git push -u origin main
Use code with caution.
Флаг -u (или --set-upstream) связывает вашу текущую ветку с origin/main. После этого можно будет писать просто git push или git pull.
Почему это может не срабатывать:
Вы не сделали коммит. Если вы добавили файлы через git add, но не написали git commit -m "сообщение", пушить нечего. Ветка в Git "оживает" только после первого коммита.
Проблемы с авторизацией. Если команда падает с ошибкой (например, снова вылезает окно логина), связь не устанавливается.
Переименование ветки. Убедитесь, что ваша локальная ветка называется так же, как в репозитории (вы уже делали git branch -M main, это правильно).
Попробуйте выполнить это по порядку:
git add . (убедитесь, что .env в игноре!)
git commit -m "fix: initial setup"
git push -u origin main
Какую конкретно ошибку выдает терминал после ввода git push -u origin main сейчас?





а в репо можно там же что то удалять? я добавил случайно env
Да, вы можете удалить файл прямо через интерфейс SourceCraft (или GitHub/GitLab), но это не совсем правильно, потому что файл останется в «истории» коммитов. Если кто-то захочет посмотреть старые версии вашего кода, он всё равно увидит ваш токен.
Вот как лучше поступить в зависимости от ситуации:
Вариант 1. Через терминал (Самый правильный)
Если вы хотите, чтобы файла не было в текущем состоянии репозитория:
Выполните: git rm --cached .env (удалит из Git, но оставит у вас на ПК).
Сделайте коммит: git commit -m "Удалил секреты из репозитория".
Сделайте пуш: git push origin main.
Вариант 2. Через сайт (Интерфейс)
Зайдите в репозиторий через браузер.
Найдите файл .env.
Нажмите на иконку корзины или кнопку Delete.
Подтвердите коммит (кнопка Commit changes внизу страницы).
Важно: После этого на компьютере вам нужно будет сделать git pull, чтобы локальная версия узнала об удалении файла.
⚠️ Главное правило безопасности
Если токен бота хоть на секунду попал в репозиторий (даже если вы его потом удалили), он считается украденным. Боты-сканеры находят такие ключи за миллисекунды.
Что нужно сделать сейчас:
Зайдите в BotFather в Telegram.
Используйте команду /revoke и выберите вашего бота.
Получите новый токен и вставьте его в свой локальный .env.
У вас уже есть файл .gitignore, чтобы .env не улетел в репозиторий снова при следующем пуше?





а как rm трогает remote репо?
Команда git rm сама по себе не трогает удаленный репозиторий (remote) мгновенно. Она работает только в вашем локальном проекте.
Вот как это происходит по шагам:
Локально: Когда вы пишете git rm --cached .env, вы просто говорите Гиту: «Забудь об этом файле, больше не следи за ним».
Запись: Чтобы Гит зафиксировал это «забывание», нужно сделать git commit.
Удаленно: Файл исчезнет из репозитория на сервере (в SourceCraft) только после того, как вы сделаете git push.
Почему это важно понимать?
Если вы просто удалите файл на сайте (через браузер), ваш локальный Гит об этом не узнает. А если вы удалите файл через git rm и сделаете commit, но не сделаете push, файл всё еще будет висеть в облаке и светить вашим токеном.
Итог, как «достучаться» до удаленного репо:
Чтобы удаление долетело до сервера, цепочка всегда такая:
git rm --cached .env → git commit -m "remove secrets" → git push.
Кстати, после удаления файла из репозитория он останется в истории прошлых коммитов. Для бота это критично — ты уже поменял токен в BotFather?





а как сервер будет знать апи если нужно для работы?
Это правильный вопрос! На сервере (где будет запущен бот) файл .env тоже должен быть, но он попадает туда не через Git.
Вот как это обычно делается:
1. Вручную на сервере
   Когда вы деплоите (размещаете) бота на сервер (например, через SSH на VPS):
   Вы клонируете код через Git (в нем есть main.py, но нет .env).
   Вы вручную создаете файл .env прямо на сервере (через команду nano .env) и вставляете туда токен.
   Бот запускается и читает этот локальный файл.
2. Через переменные окружения (Environment Variables)
   Если вы используете облачные сервисы (Yandex Cloud, Heroku, Docker):
   В панели управления сервисом есть раздел Environment Variables или Secrets.
   Вы вписываете туда BOT_TOKEN = 'ваш_токен'.
   Сервер подставит эти значения в память приложения автоматически при запуске.
3. Файл .env.example
   Чтобы вы (или другой разработчик) не забыли, какие именно переменные нужны для работы, в репозиторий кладут «пустышку» — файл .env.example:
   text
# Пример файла .env
BOT_TOKEN=вставь_сюда_токен
DB_PASSWORD=пароль_от_базы
Use code with caution.
Человек скачивает проект, копирует этот файл в .env и вписывает свои данные.
Итог: Код — в Git (публично), секреты — на сервере (приватно).
Вы планируете запускать бота на обычном сервере (VPS) или в каком-то облачном сервисе?





on:
#push:
#  - workflows: deploy-tg-bot-workflow
#    filter:
#      branches: ["master", "main"]
pull_request:
- workflows: deploy-tg-bot-workflow
filter:
source_branches: ["**", "!test**"]
target_branches: "main"

tokens:
SERVICE_CONNECTION_WITH_TOKEN:
service_connection: "default-service-connection"
scope: org

workflows:
deploy-tg-bot-workflow:
inputs:
bot-username:
type: string #- name: Field does not match the pattern /|[a-z][-a-z0-9]{1,61}[a-z0-9]/
required: true
description: Your Telegram bot username without _bot from BotFather. Name must match the pattern /|[a-z][-a-z0-9]{1,61}[a-z0-9]/
bot-token:
type: string
default: "YOUR_TG_BOT_TOKEN"
description: Your Telegram bot token from BotFather
env:
YC_BOT_NAME: ${{ inputs.bot-username }}
TG_BOT_TOKEN: ${{ inputs.bot-token }}
tasks:
- name: deploy-tg-backend-task
cubes:
- name: format-name
script:
- |
func_name=$(echo "$YC_BOT_NAME" | tr '[:upper:]' '[:lower:]' | tr -d '_')
echo "function_name=$func_name" >> $SOURCECRAFT_OUTPUT

          - name: deploy-func
            env:
              ID_TOKEN: ${{ tokens.SERVICE_CONNECTION_WITH_TOKEN.id_token }}
              YC_SA_ID: ${{ tokens.SERVICE_CONNECTION_WITH_TOKEN.service_account_id }}  
              YC_FOLDER_ID: ${{ tokens.SERVICE_CONNECTION_WITH_TOKEN.folder_id }} 
              YC_FUNCTION_NAME: ${{ cubes.format-name.outputs.function_name }}
              YC_FUNCTION_RUNTIME: nodejs22
              YC_FUNCTION_ENTRYPOINT: index.handler
              SOURCE_PATH: "./src"
              ENVIRONMENT: "BOT_TOKEN=${{ inputs.bot-token }}"
              PUBLIC: true
            image: cr.yandex/sourcecraft/yc-function:latest

          - name: register-with-botfather
            env:
              TG_BOT_TOKEN: ${{ inputs.bot-token }}
            script:
              - |
                # Check if TG_BOT_TOKEN is set and not equal to placeholder
                if [ -n "$TG_BOT_TOKEN" ] && [ "$TG_BOT_TOKEN" != "YOUR_TG_BOT_TOKEN" ]; then
                    echo "TG_BOT_TOKEN is properly set"
                    echo "Setting webhook..."
                    curl --request POST --url https://api.telegram.org/bot$TG_BOT_TOKEN/setWebhook?url=${{cubes.deploy-func.outputs.invoke_url}}
                    echo "Webhook set!"
                else
                    echo "TG_BOT_TOKEN is either not set or equals placeholder value"
                fi

          - name: get-outputs
            script:
              - |
                echo "invoke_url=${{ cubes.deploy-func.outputs.invoke_url }}"
                echo "deployment_location=${{ cubes.deploy-func.outputs.deployment_location }}"
                echo "invoke_url=${{ cubes.deploy-func.outputs.invoke_url }}" > invoke_url.txt
                echo "deployment_location=${{ cubes.deploy-func.outputs.deployment_location }}" > deployment_location.txt
            artifacts:
              paths:
                - invoke_url.txt
                - deployment_location.txt
Вижу, вы настраиваете CI/CD воркфлоу прямо в SourceCraft для деплоя в Yandex Cloud. Это крутой подход!
В вашем конфиге заложено два способа передачи токена, чтобы сервер (Cloud Function) его «знал»:
1. Через inputs (ввод вручную)
   В блоке inputs у вас прописано поле bot-token. Когда вы будете запускать этот воркфлоу в интерфейсе SourceCraft, у вас появится текстовое поле. Вы вставите туда токен, и он прокинется в переменную ENVIRONMENT для функции.
   Плюс: Не нужно хранить токен в коде.
   Минус: Нужно вводить каждый раз при ручном запуске.
2. Как сделать правильно (Secrets)
   Чтобы не вводить токен руками и не светить его в default значении (сейчас у вас там "YOUR_TG_BOT_TOKEN"), в SourceCraft (как и в GitHub Actions) используются Secrets:
   Зайдите в настройки вашего проекта в SourceCraft.
   Найдите раздел Secrets (Секреты) или Environment Variables.
   Создайте секрет с именем, например, MY_TG_TOKEN.
   В YAML-файле замените строку с токеном на использование секрета:
   yaml
   bot-token:
   type: string
   default: ${{ secrets.MY_TG_TOKEN }} # Гит подставит его сам
   Use code with caution.
   Важные замечания по вашему YAML:
   Секретный токен в деплое: В кубе deploy-func у вас стоит ENVIRONMENT: "BOT_TOKEN=${{ inputs.bot-token }}". Это правильно — именно так облачная функция узнает токен и сможет отвечать пользователям.
   Runtime: У вас указан YC_FUNCTION_RUNTIME: nodejs22. Убедитесь, что ваш бот написан на JavaScript, а не на Python. Если у вас main.py (как было видно в прошлых сообщениях), вам нужно сменить runtime на python311.
   Entrypoint: Для Python это обычно main.handler (где main — имя файла, а handler — функция внутри него).
   Ваш бот написан на Python или на Node.js? От этого зависит, заработает ли деплой с текущими настройками.





то есть только в дефолте указать? я добавил секрет  в облако, там назвал BOT_TOKEN
Да, вы можете использовать секрет, чтобы не вписывать токен вручную. Однако в YAML-конфиге SourceCraft секреты обычно прокидываются через контекст ${{ secrets.NAME }}.
Если вы уже создали секрет с именем BOT_TOKEN в настройках проекта, вам нужно отредактировать ваш YAML-файл в блоке env или inputs.
Как это прописать в вашем конфиге:
Найдите блок env (в начале воркфлоу) и измените его так:
yaml
env:
YC_BOT_NAME: ${{ inputs.bot-username }}
TG_BOT_TOKEN: ${{ secrets.BOT_TOKEN }}  # Вот так он возьмет значение из облака
Use code with caution.
Или, если вы хотите, чтобы в поле ввода (inputs) по умолчанию уже стоял ваш секрет, замените default в inputs:
yaml
bot-token:
type: string
default: ${{ secrets.BOT_TOKEN }}
description: Your Telegram bot token from BotFather
Use code with caution.
Почему это лучше "дефолта":
Безопасность: В коде (в репозитории) будет написано просто ${{ secrets.BOT_TOKEN }}, а само значение (типа 712345:AAH...) никто не увидит.
Автоматизация: При каждом пуше или PR система сама заберет актуальный ключ из настроек облака.
⚠️ Важный момент по вашему коду:
В вашем YAML указано:
YC_FUNCTION_RUNTIME: nodejs22
Но в прошлых сообщениях у вас был файл main.py. Если бот на Python, обязательно исправьте эти строки, иначе деплой упадет с ошибкой:
YC_FUNCTION_RUNTIME: python311 (или 39)
YC_FUNCTION_ENTRYPOINT: main.handler
Вы уже поменяли Runtime на Python в конфиге или бот всё-таки на JS?





короче я сделал вот так.      type: string
default: "${{secrets.BOT_TOKEN}}"
description: Your Telegram bot token from BotFather
env:
Все верно, это рабочий вариант. Теперь при запуске воркфлоу SourceCraft автоматически подставит значение из ваших секретов в это поле.
Однако, есть два важных нюанса, чтобы все прошло гладко:
1. Кавычки
   В YAML конструкции с фигурными скобками ${{ ... }} лучше писать без кавычек, если они стоят в начале строки, либо убедиться, что синтаксис не конфликтует. Правильнее будет так:
   yaml
   default: ${{ secrets.BOT_TOKEN }}
   Use code with caution.
2. Runtime (самое важное!)
   Я заметил в вашем логе ранее файл main.py. В вашем YAML сейчас указано nodejs22. Если вы деплоите Python-бота в Yandex Cloud Functions, деплой не сработает, пока вы не поменяете эти строки в блоке deploy-func:
   Runtime: YC_FUNCTION_RUNTIME: python311 (или python39)
   Entrypoint: YC_FUNCTION_ENTRYPOINT: main.handler (если в main.py у вас функция называется handler).
   Что сделать сейчас:
   Закоммитьте изменения в YAML (не забудьте git add . и git commit).
   Сделайте git push.
   Зайдите в интерфейс SourceCraft во вкладку Workflows (или Pipelines) и запустите его.
   Если в логах деплоя увидите ошибку про «Module not found» или «Entrypoint», значит нужно будет подправить именно runtime.
   Вы уже настроили в main.py функцию-обработчик (handler), которую будет вызывать облако?





а что если  я загружал апи ИИ через dotenv? там как будет уже, если файла env нету
Если вы используете библиотеку python-dotenv и вызываете load_dotenv(), то на локальном компьютере она ищет файл .env. Но на сервере (в Yandex Cloud Functions) этого файла не будет, и это нормально.
Вот как это работает в облаке:
1. Как Гит и Облако заменяют .env
   В вашем YAML-конфиге есть блок ENVIRONMENT. Когда отрабатывает деплой, SourceCraft передает эти значения напрямую в настройки облачной функции:
   yaml
   ENVIRONMENT: "BOT_TOKEN=${{ inputs.bot-token }},AI_API_KEY=${{ secrets.AI_KEY }}"
   Use code with caution.
   Эти данные попадают в системные переменные окружения (Environment Variables) сервера.
2. Нужно ли менять код?
   Библиотека dotenv работает так: если она не находит файл .env, она просто идет искать переменные в саму систему (в те самые Environment Variables).
   Ваш текущий код:
   python
   import os
   from dotenv import load_dotenv

load_dotenv() # В облаке просто ничего не найдет и пойдет дальше
api_key = os.getenv("AI_API_KEY") # Возьмет значение из настроек облака
Use code with caution.
Менять ничего не нужно! Функция os.getenv одинаково успешно читает данные как из файла .env (через dotenv), так и напрямую из настроек сервера.
Что вам нужно сделать сейчас:
Добавьте секрет для ИИ в настройки SourceCraft (например, под именем AI_API_KEY).
Обновите YAML, чтобы этот секрет тоже пробрасывался в функцию:
yaml
# В блоке deploy-func -> env
ENVIRONMENT: "BOT_TOKEN=${{ inputs.bot-token }},AI_API_KEY=${{ secrets.AI_API_KEY }}"
Use code with caution.
Главное: Убедитесь, что в коде os.getenv("ИМЯ") совпадает с тем ИМЕНЕМ, которое вы написали в YAML в строке ENVIRONMENT.
У вас в коде только один ключ для ИИ или есть еще какие-то настройки (например, ID модели)?
Кстати, не забудьте исправить YC_FUNCTION_RUNTIME: nodejs22 на python311, иначе ваш main.py просто не запустится!





on:
#push:
#  - workflows: deploy-tg-bot-workflow
#    filter:
#      branches: ["master", "main"]
pull_request:
- workflows: deploy-tg-bot-workflow
filter:
source_branches: ["**", "!test**"]
target_branches: "main"

tokens:
SERVICE_CONNECTION_WITH_TOKEN:
service_connection: "default-service-connection"
scope: org

workflows:
deploy-tg-bot-workflow:
inputs:
bot-username:
type: string #- name: Field does not match the pattern /|[a-z][-a-z0-9]{1,61}[a-z0-9]/
required: true
description: Your Telegram bot username without _bot from BotFather. Name must match the pattern /|[a-z][-a-z0-9]{1,61}[a-z0-9]/
bot-token:
type: string
default: "${{secrets.BOT_TOKEN}}"
description: Your Telegram bot token from BotFather
env:
YC_BOT_NAME: ${{ inputs.bot-username }}
TG_BOT_TOKEN: ${{ inputs.bot-token }}
tasks:
- name: deploy-tg-backend-task
cubes:
- name: format-name
script:
- |
func_name=$(echo "$YC_BOT_NAME" | tr '[:upper:]' '[:lower:]' | tr -d '_')
echo "function_name=$func_name" >> $SOURCECRAFT_OUTPUT

          - name: deploy-func
            env:
              ID_TOKEN: ${{ tokens.SERVICE_CONNECTION_WITH_TOKEN.id_token }}
              YC_SA_ID: ${{ tokens.SERVICE_CONNECTION_WITH_TOKEN.service_account_id }}
              YC_FOLDER_ID: ${{ tokens.SERVICE_CONNECTION_WITH_TOKEN.folder_id }}
              YC_FUNCTION_NAME: ${{ cubes.format-name.outputs.function_name }}
              YC_FUNCTION_RUNTIME: nodejs22
              YC_FUNCTION_ENTRYPOINT: index.handler
              SOURCE_PATH: "./src"
              ENVIRONMENT: "BOT_TOKEN=${{ inputs.bot-token }}"
              PUBLIC: true
            image: cr.yandex/sourcecraft/yc-function:latest

          - name: register-with-botfather
            env:
              TG_BOT_TOKEN: ${{ inputs.bot-token }}
            script:
              - |
                # Check if TG_BOT_TOKEN is set and not equal to placeholder
                if [ -n "$TG_BOT_TOKEN" ] && [ "$TG_BOT_TOKEN" != "YOUR_TG_BOT_TOKEN" ]; then
                    echo "TG_BOT_TOKEN is properly set"
                    echo "Setting webhook..."
                    curl --request POST --url https://api.telegram.org/bot$TG_BOT_TOKEN/setWebhook?url=${{cubes.deploy-func.outputs.invoke_url}}
                    echo "Webhook set!"
                else
                    echo "TG_BOT_TOKEN is either not set or equals placeholder value"
                fi

          - name: get-outputs
            script:
              - |
                echo "invoke_url=${{ cubes.deploy-func.outputs.invoke_url }}"
                echo "deployment_location=${{ cubes.deploy-func.outputs.deployment_location }}"
                echo "invoke_url=${{ cubes.deploy-func.outputs.invoke_url }}" > invoke_url.txt
                echo "deployment_location=${{ cubes.deploy-func.outputs.deployment_location }}" > deployment_location.txt
            artifacts:
              paths:
                - invoke_url.txt
                - deployment_location.txt



из за чего может быть ошибка запуска на сервере
Судя по твоему YAML и предыдущим сообщениям, у тебя есть три критические ошибки, из-за которых деплой либо не запустится, либо бот не будет отвечать:
1. Неверный Runtime (самое вероятное)
   В конфиге стоит YC_FUNCTION_RUNTIME: nodejs22. Но мы видели у тебя файл main.py. Яндекс.Облако попытается запустить твой Python-код движком Node.js и сразу упадет с ошибкой.
   Как исправить:
   yaml
   YC_FUNCTION_RUNTIME: python311
   Use code with caution.
2. Неверный Entrypoint
   У тебя указано index.handler. Для Python-функции это означает: «ищи файл index.py и в нем функцию handler». Если твой файл называется main.py, облако его не найдет.
   Как исправить:
   yaml
   YC_FUNCTION_ENTRYPOINT: main.handler
   Use code with caution.
   (И убедись, что внутри main.py есть функция с именем handler, которая принимает event и context).
3. Неверный путь к коду (SOURCE_PATH)
   У тебя стоит SOURCE_PATH: "./src". Это значит, что Гит будет искать папку src в твоем репозитории и загружать только её. Если твои файлы (main.py, requirements.txt) лежат в корне проекта (в папке TGBOT), облако получит пустую папку.
   Как исправить:
   yaml
   SOURCE_PATH: "./"
   Use code with caution.
4. Проблема с кавычками в Secrets
   Строка default: "${{secrets.BOT_TOKEN}}" может быть воспринята как обычный текст из-за кавычек.
   Как исправить:
   yaml
   default: ${{ secrets.BOT_TOKEN }}
   Use code with caution.
   Итоговый чек-лист для блока deploy-func:
   Проверь, чтобы эти строки выглядели так:
   yaml
   - name: deploy-func
   env:
   # ... (остальные переменные)
   YC_FUNCTION_RUNTIME: python311
   YC_FUNCTION_ENTRYPOINT: main.handler
   SOURCE_PATH: "./"
   ENVIRONMENT: "BOT_TOKEN=${{ inputs.bot-token }},AI_API_KEY=${{ secrets.AI_API_KEY }}"
   Use code with caution.
   Подсказать, как должен выглядеть минимальный handler в main.py, чтобы Яндекс.Облако смогло его запустить?





Visually searched image
Эта ошибка означает, что ваш воркфлоу пытается использовать подключение к облаку, которого не существует в настройках вашего проекта SourceCraft.
В блоке tokens у вас указано:
service_connection: "default-service-connection"
Как это исправить:
Зайдите в настройки репозитория в SourceCraft (Settings).
Найдите раздел Service Connections (Сервисные подключения).
Вам нужно создать подключение к Yandex Cloud.
Важно: Имя этого подключения должно точно совпадать с тем, что написано в YAML.
Либо назовите его в интерфейсе default-service-connection.
Либо посмотрите, какое имя у вас уже есть, и замените его в YAML-файле.
Почему это нужно?
Это подключение — это «мостик» между SourceCraft и Yandex Cloud. Оно содержит данные о сервисном аккаунте, который имеет права создавать функции в вашем облаке. Без него система не может получить ID_TOKEN и FOLDER_ID, которые нужны для деплоя.
Краткий план действий:
Проверьте вкладку Service Connections.
Если там пусто — создайте новое (понадобится JSON-ключ сервисного аккаунта из Yandex Cloud).
Если там уже есть подключение (например, с именем yc-link), просто замените default-service-connection на yc-link в коде.
Вы уже создавали сервисный аккаунт в консоли Yandex Cloud для этого бота?





Visually searched image
Судя по тексту ошибки в углу экрана, проблема в правах доступа внутри самого Yandex Cloud. Система не может создать связь, потому что у вашего аккаунта недостаточно полномочий или есть проблемы с биллингом.
Что нужно проверить (по шагам):
Биллинг (Оплата):
Ошибка прямо говорит: ensure that billing account is active. Зайдите в консоль Yandex Cloud и проверьте, что ваш платежный аккаунт в статусе «Активен». Если это пробный период, убедитесь, что он не закончился.
Права сервисного аккаунта yrys:
Чтобы SourceCraft мог деплоить функции, у сервисного аккаунта, который вы выбрали (на скриншоте это yrys), должны быть назначены роли в этом каталоге (default):
editor (или как минимум functions.editor)
iam.serviceAccounts.user
Важно: Для создания Workload Identity (как просит ошибка) у вас самих (как пользователя) должны быть права admin или resource-manager.clouds.owner на это облако.
Лимиты и квоты:
Иногда создание Workload Identity Federation (это механизм, через который SourceCraft общается с облаком) может быть ограничено политиками организации.
Что сделать прямо сейчас:
Перейдите в консоль Yandex Cloud в каталог default.
Проверьте раздел «Биллинг».
Если там всё ок, попробуйте нажать кнопку «Синхронизировать» (на вашем скриншоте она справа) — иногда это обновляет статус прав.
Если не помогло, попробуйте создать новый сервисный аккаунт в консоли облака специально для SourceCraft и дать ему роль admin на этот каталог, а затем выбрать его в этом окне.
У вас привязан активный платежный аккаунт в облаке? (Без него Yandex Cloud блокирует любые автоматические действия через API).





в тарифном плане?
Да, именно так. В Yandex Cloud «тарифный план» напрямую связан с вашим Платежным аккаунтом. Если он находится в статусе «Приостановлен» или «Закрыт», облако запрещает создавать любые ресурсы, включая те, что нужны для работы SourceCraft.
Что нужно проверить в консоли Yandex Cloud:
Статус аккаунта:
Зайдите в раздел Биллинг. Посмотрите на статус вашего аккаунта. Он должен быть «Активен».
Если вы используете пробный период, проверьте, не закончились ли средства или 60 дней.
Если аккаунт «Приостановлен», нужно привязать карту или пополнить баланс.
Привязка к каталогу:
Убедитесь, что ваш каталог (в данном случае default) привязан к этому активному платежному аккаунту. Обычно это видно в настройках каталога.
Права на Workload Identity:
Ошибка на скриншоте также упоминает Workload Identity Federation. Чтобы SourceCraft мог создать эту связку, у вашего пользователя (которым вы вошли в облако) должна быть роль iam.workloadIdentityFederation.admin или просто admin на уровне облака.
Почему это вылезло сейчас?
Когда вы нажимаете «Создать сервисное подключение», SourceCraft пытается создать в вашем облаке специальную «доверенную зону». Это технически сложная операция, которая требует полноценного доступа к биллингу и высоких прав доступа.
Ваш план действий:
Зайдите в Биллинг, активируйте его, если он заблокирован.
В разделе IAM проверьте, что у вас (вашего пользователя) есть роль Администратор.
После этого вернитесь в SourceCraft и попробуйте нажать кнопку создания снова.
У вас это личный аккаунт или корпоративный (от организации)? На корпоративных часто бывают запреты от системных администраторов.





надо платежный аккаунт создавать?
Да, в Yandex Cloud платежный аккаунт (billing account) обязателен, даже если вы планируете пользоваться только бесплатными лимитами (Free Tier). Без него облако просто не даст создать ресурсы программным путем.
Вот как это работает:
1. Почему это нужно?
   Ошибка на вашем скриншоте прямо говорит: ensure that billing account is active. Яндекс должен знать, кто «заказывает музыку» и к кому привязаны ресурсы (даже если они стоят 0 рублей).
2. Как его создать:
   Зайдите в Консоль Yandex Cloud — Биллинг.
   Нажмите «Создать платежный аккаунт».
   Выберите тип (Физическое лицо / Юрлицо).
   Привяжите банковскую карту. С неё могут списать и сразу вернуть 1-11 рублей для проверки.
   После этого аккаунт станет «Активен».
3. Бесплатно ли это?
   У Yandex Cloud есть Free Tier для облачных функций:
   Первые 1 000 000 вызовов в месяц — бесплатно.
   Первые 10 ГБ-час оперативной памяти — бесплатно.
   Ваш бот, скорее всего, полностью уложится в эти лимиты, и вы ничего не будете платить, но активный платежный аккаунт всё равно должен быть в системе.
4. Что делать после создания?
   Когда в консоли облака статус станет «Активен»:
   Вернитесь в SourceCraft на страницу создания Service Connection.
   Попробуйте нажать кнопку «Создать» снова. Ошибка про права и биллинг должна исчезнуть.
   Важно: Убедитесь, что ваш каталог (folder), в который вы деплоите бота, привязан к этому новому платежному аккаунту (это делается в настройках аккаунта в разделе «Облака и каталоги»).
   У вас уже есть карта, которую можно привязать, или возникли сложности с регистрацией в биллинге?





я создал биллинг и не получил грант
Грант в Yandex Cloud (обычно это 4000 рублей на 60 дней) выдается автоматически только при самой первой регистрации платежного аккаунта. Если вы его не получили, это может быть по нескольким причинам:
Почему грант мог не появиться:
Повторная регистрация: Если ваша карта или номер телефона уже использовались в другом аккаунте Яндекса для облака, грант второй раз не дадут.
Тип аккаунта: Иногда гранты не начисляются мгновенно, или требуется подтверждение личности (если аккаунт создан на юрлицо).
Акция закончилась: Условия предоставления грантов иногда меняются.
Хорошая новость: Бот будет работать и без гранта
Для вашего Telegram-бота грант не обязателен. Как я упоминал раньше, в Yandex Cloud есть Free Tier (бесплатный уровень):
1 миллион вызовов функций в месяц — 0 рублей.
Для маленького бота этого хватит с огромным запасом. Деньги с карты списываться не будут, пока вы не превысите этот лимит.
Что нужно сделать прямо сейчас, чтобы деплой заработал:
Даже если на балансе 0 рублей и гранта нет, главное — чтобы статус платежного аккаунта был «АКТИВЕН».
Проверьте статус: В разделе Биллинг должно быть написано «Активен» (Active).
Привяжите облако к биллингу:
В том же разделе «Биллинг» перейдите на вкладку «Облака и каталоги».
Убедитесь, что ваше облако привязано к созданному аккаунту. Если нет — нажмите «Привязать».
Попробуйте создать Service Connection снова:
Вернитесь в SourceCraft и нажмите кнопку «Создать сервисное подключение». Теперь ошибка billing account is active должна исчезнуть.
Статус аккаунта в консоли сейчас «Активен»? Если да, можно пробовать деплоить!
Visually searched image
Отлично, консоль активна, облако и каталог (default) на месте. Теперь финишная прямая по настройке связи.
Судя по скриншоту, у тебя всё готово. Давай проверим, пройдут ли теперь настройки в SourceCraft:
1. Повторная попытка создания Service Connection
   Вернись в окно создания сервисного подключения в SourceCraft (где была красная ошибка про биллинг) и нажми кнопку «Создать» еще раз.
   Если биллинг активировался, ошибка должна исчезнуть.
   Если кнопка «Выбрать» (напротив организации/облака) не нажимается, нажми «Синхронизировать» рядом.
2. Что делать, если ошибка «Permission denied» осталась?
   Если биллинг активен, но ошибка про Workload Identity Federation всё еще висит, значит твоему пользователю (твоей личной почте) не хватает прав администратора в облаке.
   Как проверить права:
   В консоли Yandex Cloud (что на скриншоте) нажми на название облака (src-user-cloud-yavkontakto).
   Слева выбери раздел «IAM» (пользователи и роли).
   Найди в списке себя (свою почту) и нажми на три точки -> «Изменить роли».
   Добавь себе роль admin или resource-manager.clouds.owner на всё облако.
3. Последний штрих в YAML
   Как только создашь подключение в SourceCraft, убедись, что его имя (например, default-service-connection) буквально совпадает с тем, что написано в твоем коде:
   yaml
   tokens:
   SERVICE_CONNECTION_WITH_TOKEN:
   service_connection: "ИМЯ_КОТОРОЕ_ТЫ_ДАЛ_В_ИНТЕРФЕЙСЕ"
   Use code with caution.
   Пробуй нажать кнопку создания в SourceCraft. Какое сообщение вылезет теперь?
   Не забудь: Когда деплой наконец запустится, поменяй в YAML YC_FUNCTION_RUNTIME: nodejs22 на python311, иначе бот не поймет твой main.py!





Visually searched image
ну вот
Победа! Сервисное подключение создано. Теперь SourceCraft может официально «общаться» с твоим облаком.
Осталось сделать последние три критические правки в твоем YAML-файле, чтобы деплой не упал с технической ошибкой. Судя по скриншоту, тебе нужно привести блок tokens и настройки деплоя в соответствие с реальностью.
Вот как должен выглядеть твой конфиг сейчас:
1. Блок Tokens
   В интерфейсе написано scope: repo, а в твоем прошлом коде было scope: org. Исправь на repo, чтобы права доступа сошлись:
   yaml
   tokens:
   SERVICE_CONNECTION_WITH_TOKEN:
   service_connection: "default-service-connection"
   scope: repo  # Исправлено с org на repo
   Use code with caution.
2. Блок Deploy-func (Самое важное для Python)
   Так как у тебя main.py, обязательно поменяй среду выполнения и точку входа, иначе Яндекс попытается запустить Python через Node.js и выдаст ошибку:
   yaml
   - name: deploy-func
   env:
   # ... твои ID_TOKEN, YC_SA_ID и т.д. остаются как были
   YC_FUNCTION_RUNTIME: python311      # ИСПРАВЛЕНО (было nodejs22)
   YC_FUNCTION_ENTRYPOINT: main.handler # ИСПРАВЛЕНО (было index.handler)
   SOURCE_PATH: "./"                   # ИСПРАВЛЕНО (было ./src)
   ENVIRONMENT: "BOT_TOKEN=${{ inputs.bot-token }}"
   PUBLIC: true
   Use code with caution.
   Что делать дальше:
   Сохрани YAML с этими правками.
   Сделай коммит и пуш:
   bash
   git add .
   git commit -m "fix: update ci config for python and service connection"
   git push origin main
   Use code with caution.
   Зайди в SourceCraft в раздел Автоматизации (Workflows) и запусти деплой.
   Важный нюанс: Убедись, что в твоем main.py функция называется именно handler и она принимает два аргумента: def handler(event, context):.
   Хочешь проверить, правильно ли написан этот handler для облака, прежде чем пушить?





а питон 311?  у меня 3.14.0
Яндекс.Облако пока не поддерживает версию 3.14 (она вообще еще находится в стадии разработки). В облачных функциях доступны только стабильные версии.
Самая актуальная и стабильная версия в Яндекс.Облаке на данный момент — python311.
Что тебе нужно сделать:
В YAML-файле: Оставь или напиши именно YC_FUNCTION_RUNTIME: python311.
Не переживай: Код, написанный на 3.12 или 3.14 (если ты не используешь совсем специфические новые фишки), будет отлично работать на 3.11. Грамматика Python очень стабильна.
В файле requirements.txt: Убедись, что ты не прописал там жестко версию Python. Там должны быть только библиотеки (например, aiogram или telebot).
Локально: Тебе не нужно удалять свой Python 3.14. Просто знай, что на сервере код будет исполняться средой 3.11.
Итоговый блок в YAML должен выглядеть так:
yaml
- name: deploy-func
env:
# ... твои токены и ID
YC_FUNCTION_RUNTIME: python311
YC_FUNCTION_ENTRYPOINT: main.handler
SOURCE_PATH: "./"
# ... остальное
Use code with caution.
Кстати, проверь свой main.py:
Яндекс.Облако ожидает, что в файле есть функция-вход, которая выглядит примерно так:
python
def handler(event, context):
# твой код обработки сообщения от Телеграм
return {
'statusCode': 200,
'body': 'ok',
}
Use code with caution.
Если у тебя там просто bot.polling(), то в облаке (через Webhook) это не заработает. Твой бот сейчас настроен на работу через Webhook или Polling?





import asyncio
import os

from aiogram import Bot, Dispatcher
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

async def handler(event:dict, context):
print(f"{event}")
print(f"{context}")
return {"statusCode":200, "body":""}

if __name__=='__main__':
asyncio.run(main())
Ваш текущий код содержит две разные логики: Polling (через asyncio.run(main())) и Webhook (через handler). Для работы в Яндекс Облаке через тот YAML-конфиг, который вы настроили, Polling не подходит.
Яндекс Облако само вызывает функцию handler, когда в Telegram прилетает сообщение. Ваш код нужно адаптировать, чтобы handler «скармливал» входящие данные в Dispatcher.
Исправленный код main.py для работы в облаке:
python
import asyncio
import os
import json
from aiogram import Bot, Dispatcher, types
from aiogram.filters import Command
from aiogram.types import Message

# Токен берется из переменных окружения, которые вы настроили в YAML
BOT_TOKEN = os.getenv('BOT_TOKEN')

bot = Bot(token=BOT_TOKEN)
dp = Dispatcher()

# Обработчик команды /start
@dp.message(Command("start"))
async def handle_start(message: Message):
await message.answer("Салам! Я работаю в облаке!")

# Главная функция для Яндекс Облака
async def handler(event, context):
"""Этот метод вызывается облаком при получении Webhook от Telegram"""

    # 1. Проверяем, что пришло тело сообщения
    if event.get("body"):
        # 2. Превращаем JSON из строки в объект
        update_data = json.loads(event["body"])
        update = types.Update(**update_data)
        
        # 3. Прокидываем обновление в Dispatcher
        await dp.feed_update(bot, update)
        
    return {
        "statusCode": 200,
        "body": "ok"
    }

# Эта часть нужна только для локального запуска на компе (тестирование)
if __name__ == '__main__':
async def local_main():
print("Запуск в режиме Polling для теста...")
await dp.start_polling(bot)

    asyncio.run(local_main())
Use code with caution.
Почему это важно:
dp.feed_update: В облаке бот не "слушает" сервер Telegram постоянно (polling), а просто ждет, когда само Облако передаст ему данные через handler.
json.loads(event["body"]): Telegram присылает данные в поле body. Нам нужно превратить их в объект, который поймет aiogram.
Безопасность: Файл .env вам больше не нужен в коде, так как os.getenv('BOT_TOKEN') возьмет значение из настроек, которые прокинет ваш CI/CD воркфлоу.
Что сделать теперь:
Замените код в main.py на этот.
Проверьте файл requirements.txt. В нем должны быть:
text
aiogram
Use code with caution.
Сделайте git add ., git commit и git push.
После деплоя SourceCraft сам выполнит команду setWebhook, и Telegram начнет отправлять сообщения в вашу функцию.
Готовы запускать деплой или нужно пояснить, как работает передача update в облаке?





env:
id_token: ${{ tokens.SERVICE_CONNECTION.id_token }}
yc_sa_id: ${{ tokens.SERVICE_CONNECTION.service_account_id }}
yc_folder_id: ${{ tokens.SERVICE_CONNECTION.folder_id }}
тут мне надо тоже так писать?
Да, в блоке env внутри задачи (task) вам нужно использовать именно те названия, которые вы определили в блоке tokens.
В вашем YAML-файле ранее вы назвали это соединение SERVICE_CONNECTION_WITH_TOKEN. Поэтому в шаге деплоя нужно писать именно это имя.
Вот как это должно выглядеть в вашем случае:
yaml
- name: deploy-func
env:
# Здесь мы берем данные из токена, который описали в начале файла
ID_TOKEN: ${{ tokens.SERVICE_CONNECTION_WITH_TOKEN.id_token }}
YC_SA_ID: ${{ tokens.SERVICE_CONNECTION_WITH_TOKEN.service_account_id }}
YC_FOLDER_ID: ${{ tokens.SERVICE_CONNECTION_WITH_TOKEN.folder_id }}

              # Остальные настройки
              YC_FUNCTION_NAME: ${{ cubes.format-name.outputs.function_name }}
              YC_FUNCTION_RUNTIME: python311
              YC_FUNCTION_ENTRYPOINT: main.handler
              SOURCE_PATH: "./"
              ENVIRONMENT: "BOT_TOKEN=${{ inputs.bot-token }}"
              PUBLIC: true
Use code with caution.
Почему это важно:
Связь имен: Гит ищет соответствие. Если вверху (в секции tokens) у вас написано SERVICE_CONNECTION_WITH_TOKEN, а внизу вы напишете просто SERVICE_CONNECTION, система выдаст ошибку, что такая переменная не найдена.
Регистр: В YAML-файлах обычно принято писать ключи токенов капсом (заглавными буквами), как у вас и сделано.
Итоговый чек-лист перед git push:
В секции tokens стоит scope: repo (как на скриншоте из настроек).
Имя токена SERVICE_CONNECTION_WITH_TOKEN совпадает и вверху, и внизу.
YC_FUNCTION_RUNTIME исправлен на python311
default: "${{secrets.BOT_TOKEN}}"
Да, в блоке env внутри задачи deploy-func вам нужно использовать те же самые имена, которые вы указали в блоке tokens в начале файла.
Если в начале файла (в секции tokens) вы назвали переменную SERVICE_CONNECTION_WITH_TOKEN, то и ниже в env нужно обращаться именно к ней.
Вот как это должно выглядеть (сверяем имена):
1. В начале файла (объявление):
   yaml
   tokens:
   SERVICE_CONNECTION_WITH_TOKEN: # <--- Запомните это имя
   service_connection: "default-service-connection"
   scope: repo
   Use code with caution.
2. В блоке задачи деплоя (использование):
   yaml
   - name: deploy-func
   env:
   # Используем то же имя, что и выше
   ID_TOKEN: ${{ tokens.SERVICE_CONNECTION_WITH_TOKEN.id_token }}
   YC_SA_ID: ${{ tokens.SERVICE_CONNECTION_WITH_TOKEN.service_account_id }}
   YC_FOLDER_ID: ${{ tokens.SERVICE_CONNECTION_WITH_TOKEN.folder_id }}

              # Остальные настройки
              YC_FUNCTION_RUNTIME: python311
              YC_FUNCTION_ENTRYPOINT: main.handler
              SOURCE_PATH: "./"
              ENVIRONMENT: "BOT_TOKEN=${{ inputs.bot-token }}"
              PUBLIC: true
Use code with caution.
Про кавычки в default: "${{secrets.BOT_TOKEN}}":
Я рекомендую их убрать или оставить так, если SourceCraft их проглатывает, но лучше писать чисто:
default: ${{ secrets.BOT_TOKEN }}
Почему это важно:
Если вы напишете просто tokens.SERVICE_CONNECTION, а назвали её SERVICE_CONNECTION_WITH_TOKEN, Гит выдаст ошибку, что переменная не найдена, и не сможет авторизоваться в облаке.
Итог: Просто убедитесь, что слово после tokens. совпадает с тем, что вы написали в самой верхней части YAML.
Готовы делать финальный push и смотреть, как летит деплой?





Visually searched image
Эта ошибка workflow_names: value is required означает, что SourceCraft не понимает, какой именно сценарий (workflow) нужно запустить при возникновении события (например, при пуше или создании Pull Request).
В вашем YAML-файле в самом начале есть блок on:, и там, скорее всего, закомментированы или некорректно указаны связи.
Как исправить:
Проверьте самое начало файла. Секция on должна четко указывать имя воркфлоу, которое вы описали ниже (в вашем случае это deploy-tg-bot-workflow).
Сделайте вот так (раскомментируйте и проверьте имена):
yaml
on:
push: # Теперь деплой будет запускаться сам при каждом пуше в эти ветки
- workflows: deploy-tg-bot-workflow # ИМЯ ДОЛЖНО СОВПАДАТЬ С ТЕМ, ЧТО НИЖЕ
filter:
branches: ["main", "master"]
pull_request:
- workflows: deploy-tg-bot-workflow
filter:
source_branches: ["**", "!test**"]
target_branches: "main"
Use code with caution.
На что обратить внимание:
Имя воркфлоу: Слово после - workflows: должно быть точно таким же, как название в блоке workflows: (у вас это deploy-tg-bot-workflow).
Отступы: В YAML это критично. Убедитесь, что - workflows находится под push с отступом в 2 или 4 пробела.
Почему это произошло?
Когда вы нажимаете кнопку запуска в интерфейсе или делаете пуш, система смотрит в секцию on. Если там все закомментировано знаками #, Гит «не видит» доступных сценариев для выполнения и выдает ошибку, что список имен пуст (value is required).
Попробуйте раскомментировать блок push и запушить файл снова. Ошибка должна исчезнуть.
Хотите, я соберу весь ваш YAML в один готовый блок, чтобы вы могли просто скопировать и проверить отступы?





inputs:
bot-username:
type: string #- name: Field does not match the pattern /|[a-z][-a-z0-9]{1,61}[a-z0-9]/
required: true
description: Your Telegram bot username without _bot


вот в каком месте мне вводить имя бота?
Имя бота нужно вводить в интерфейсе SourceCraft, а не в самом коде.
Так как вы прописали это в секции inputs, при запуске воркфлоу вручную у вас появится всплывающее окно или форма с текстовым полем.
Где именно это искать:
Зайдите в ваш репозиторий в SourceCraft через браузер.
Перейдите на вкладку «Automation» (Автоматизация) или «Workflows».
Выберите ваш воркфлоу deploy-tg-bot-workflow.
Нажмите кнопку «Run» (Запустить) или «Execute».
В этот момент появится форма, где будет поле bot-username. Туда и впишите имя (например, my_cool_bot).
Важный нюанс по формату имени:
В комментарии к вашему коду указано правило: [a-z][-a-z0-9]. Это значит, что имя, которое вы вводите, будет использовано для названия функции в Облаке. Поэтому:
Используйте только маленькие латинские буквы, цифры и дефис.
Не используйте пробелы, нижние подчеркивания _ (скрипт в вашем YAML их удалит сам, но лучше не рисковать) и заглавные буквы.
Если вы хотите, чтобы оно подставлялось автоматически:
Если вам надоело вводить его руками, вы можете добавить строку default прямо в код:
yaml
bot-username:
type: string
required: true
default: "имя_вашего_бота" # Впишите сюда имя, и оно будет в поле по умолчанию
description: Your Telegram bot username without _bot
Use code with caution.
Вы уже пробовали нажать кнопку «Run» в интерфейсе SourceCraft? Если ошибка workflow_names всё еще висит, значит, нужно сначала исправить блок on:, как я писал выше.





Visually searched image
Эта ошибка возникает, потому что вы пытаетесь запустить воркфлоу (вероятно, через автоматический push), но система не знает, какое имя бота использовать, так как оно отмечено как обязательное (required: true), а значения по умолчанию нет.
Чтобы это исправить, у вас есть два пути:
Вариант 1. Указать имя по умолчанию в коде (Рекомендуется)
Просто впишите имя вашего бота прямо в YAML-файл. Тогда при каждом пуше система будет брать его сама:
yaml
inputs:
bot-username:
type: string
required: true
default: "tgassist"  # Впишите сюда название вашего бота (маленькими буквами)
description: Your Telegram bot username
Use code with caution.
Вариант 2. Запустить вручную через интерфейс
Если вы не хотите прописывать имя в коде:
Зайдите в раздел Automation -> Workflows в SourceCraft.
Выберите ваш воркфлоу.
Нажмите кнопку Run (или «Запустить»).
Появится окно, где система попросит вас ввести bot-username. Введите его и нажмите «Ок».
Почему возникла ошибка сейчас?
Когда вы делаете git push, воркфлоу запускается автоматически. Но так как в коде стоит required: true и нет default, Гит "спотыкается", потому что ему неоткуда взять это имя в автоматическом режиме.
Совет: Лучше используйте Вариант 1, чтобы деплой происходил сам собой при каждом обновлении кода.
Уже придумали имя для функции в облаке (оно должно быть уникальным)? Можно просто использовать название бота.





Visually searched image
ты же предложил мне писать default: "${{secrets.BOT_TOKEN}}"
Ошибка value source 'secrets' not defined означает, что вы пытаетесь использовать секреты там, где система SourceCraft их «не видит» напрямую.
В блоке inputs нельзя использовать конструкцию ${{ secrets... }}, потому что инпуты предназначены для ввода текста человеком, а не для автоматического подтягивания паролей из базы.
Как исправить (2 шага):
Шаг 1. В блоке inputs уберите секрет
Просто оставьте поле для токена пустым или с текстом-заглушкой. Это поле будет использоваться, только если вы захотите ввести токен вручную при запуске.
yaml
bot-token:
type: string
default: ""  # Уберите отсюда ${{ secrets... }}
description: Your Telegram bot token
Use code with caution.
Шаг 2. В блоке env пропишите секрет напрямую
В этом месте секреты работают идеально. Исправьте начало блока workflows:
yaml
env:
YC_BOT_NAME: ${{ inputs.bot-username }}
# Если инпут пустой, берем токен из секретов облака
TG_BOT_TOKEN: ${{ inputs.bot-token || secrets.BOT_TOKEN }}
Use code with caution.
Почему так произошло?
Моя прошлая рекомендация по default в inputs не сработала, так как SourceCraft строго разделяет пользовательский ввод и секреты организации. Секреты доступны только внутри выполнения задач (tasks) или в глобальном env.
Что сделать сейчас:
В YAML-файле удалите ${{ secrets.BOT_TOKEN }} из раздела inputs.
Убедитесь, что в разделе env (сразу под inputs) написано: TG_BOT_TOKEN: ${{ secrets.BOT_TOKEN }}.
Сделайте git push.
Важный момент: Проверьте в интерфейсе SourceCraft (Settings -> Secrets), что ваш секрет называется именно BOT_TOKEN (большими буквами). Если там другое имя, замените его в коде.
Попробуем запустить после этой правки?





deploy-tg-bot-workflow
Ошибка за 18 сек
deploy-tg-backend-task
Ошибка за 18 сек
#create-environment
Успех за 1 сек
#git-clone
Успех за 2 сек
format-name
Успех за 1 сек
#prepare-image-for-deploy-func
Успех за 3 сек
deploy-func
Ошибка за 9 сек
1
2
3
4
5
6
7
8
9
10
11
12
13
14
15
16
17
18
19
20
21
22
23
24
25
26
27
28
29
30
31
32
33
34
35
36
37
38
39
40
41
42
Yandex Cloud CLI 0.171.0 linux/amd64
YC_IAM_TOKEN is not set. Getting IAM token...
YC_FUNCTION_MEMORY is not set. Using default value: 128m
Default values:
YC_FUNCTION_NAME: tgbotassist
YC_FUNCTION_MEMORY: 128m
YC_FUNCTION_RUNTIME: python311
YC_FUNCTION_ENTRYPOINT: main.handler
SOURCE_PATH: ./src
Setting up yc cli...
Checking if function exists...
ERROR: failed to find function with name "tgbotassist" in the folder "b1gl13jb99g6fevtbn5n": rpc error: code = Unauthenticated desc = UNAUTHENTICATED: The token is invalid


client-request-id: d149ba6d-3537-4df1-9fe2-c3813dfd49b4
client-trace-id: 5368aa9d-6044-45e3-ad16-dbdc653a9946

Use client-request-id, client-trace-id for investigation of issues in cloud support
If you are going to ask for help of cloud support, please send the following trace file: /root/.config/yandex-cloud/logs/2026-04-26T19-38-40.482-yc_serverless_function_get.txt
Function does not exist. Creating new function...
ERROR: rpc error: code = Unauthenticated desc = UNAUTHENTICATED: The token is invalid


client-request-id: ccf472b9-df85-4279-9d6b-c61c85afb1ec
client-trace-id: e7944d33-3dab-401a-838f-39f764a7cd74

Use client-request-id, client-trace-id for investigation of issues in cloud support
If you are going to ask for help of cloud support, please send the following trace file: /root/.config/yandex-cloud/logs/2026-04-26T19-38-40.773-yc_serverless_function_create.txt
Deploying new function version...
ERROR: failed to find function with name "tgbotassist" in the folder "b1gl13jb99g6fevtbn5n": rpc error: code = Unauthenticated desc = UNAUTHENTICATED: The token is invalid


client-request-id: 70ecd609-1b2e-4aa7-aacf-018a34b7d478
client-trace-id: 2ca63c49-4400-4ec6-8555-8cb696cd9c98

Use client-request-id, client-trace-id for investigation of issues in cloud support
If you are going to ask for help of cloud support, please send the following trace file: /root/.config/yandex-cloud/logs/2026-04-26T19-38-41.046-yc_serverless_function_version_create.txt
Function info:

-----
❌ Fail: Function deployment failed.
Ошибка UNAUTHENTICATED: The token is invalid говорит о том, что SourceCraft не смог авторизоваться в твоем Яндекс Облаке. Хотя «мостик» (Service Connection) создан, данные из него не попадают в процесс деплоя.
Судя по логу, у тебя в YAML есть две нестыковки:
1. Ошибка в SOURCE_PATH (из-за этого деплой упадет позже)
   В логе написано: SOURCE_PATH: ./src. Но мы выяснили, что твои файлы лежат в корне.
   Исправь в YAML: SOURCE_PATH: "./"
2. Главная причина: Токен авторизации
   В логе написано: YC_IAM_TOKEN is not set. Это значит, что переменная ID_TOKEN в блоке deploy-func пустая или имеет неправильное имя.
   Давай проверим твой блок tokens и deploy-func. Они должны выглядеть строго вот так (проверь каждую букву):
   yaml
   tokens:
   SERVICE_CONNECTION_WITH_TOKEN: # Это имя должно быть ТАКИМ ЖЕ ниже
   service_connection: "default-service-connection"
   scope: repo

workflows:
deploy-tg-bot-workflow:
# ... блоки inputs и env ...
tasks:
- name: deploy-tg-backend-task
cubes:
# ... блоки clone и format ...
- name: deploy-func
env:
# ВНИМАНИЕ: Проверь, чтобы имя совпало с SERVICE_CONNECTION_WITH_TOKEN
ID_TOKEN: ${{ tokens.SERVICE_CONNECTION_WITH_TOKEN.id_token }}
YC_SA_ID: ${{ tokens.SERVICE_CONNECTION_WITH_TOKEN.service_account_id }}
YC_FOLDER_ID: ${{ tokens.SERVICE_CONNECTION_WITH_TOKEN.folder_id }}

              YC_FUNCTION_NAME: ${{ cubes.format-name.outputs.function_name }}
              YC_FUNCTION_RUNTIME: python311
              YC_FUNCTION_ENTRYPOINT: main.handler
              SOURCE_PATH: "./" # Исправь здесь!
              ENVIRONMENT: "BOT_TOKEN=${{ secrets.BOT_TOKEN }}"
              PUBLIC: true
            image: cr.yandex/sourcecraft/yc-function:latest
Use code with caution.
Почему это не работало:
Регистр: Если в tokens написано SERVICE_CONNECTION_WITH_TOKEN, а в env ты написал SERVICE_CONNECTION (без хвоста), то ID_TOKEN будет пустым.
Scope: На скриншоте настроек у тебя было scope: repo. Убедись, что в YAML в блоке tokens тоже стоит scope: repo.
Что сделать сейчас:
Исправь SOURCE_PATH на ./.
Проверь, чтобы имя токена (SERVICE_CONNECTION_WITH_TOKEN) было одинаковым в начале файла и внутри задачи деплоя.
Сделай git push и запусти заново.
Кстати, ты уверен, что в настройках Service Connection в SourceCraft выбран именно тот сервисный аккаунт, у которого есть права в облаке?





Visually searched image
Ага, вижу структуру папок! Это меняет дело. Судя по скриншоту, у тебя код лежит внутри папки src.
Значит, в логе SOURCE_PATH: ./src — это было правильно. Но ошибка UNAUTHENTICATED всё равно блокирует всё остальное.
Давай поправим YAML окончательно:
1. Исправь SOURCE_PATH обратно на ./src (так как файлы бота у тебя именно там).
2. Главное — лечим авторизацию.
   Проблема в том, что ID_TOKEN не доходит до Яндекса. Давай проверим твой блок tokens. Сделай его максимально простым, как просит SourceCraft:
   yaml
   tokens:
# Используй короткое и понятное имя
MY_YC_TOKEN:
service_connection: "default-service-connection"
scope: repo # Именно так было на твоем скриншоте настроек!

workflows:
deploy-tg-bot-workflow:
# ... inputs и env ...
tasks:
- name: deploy-tg-backend-task
cubes:
# ... git-clone и format-name ...
- name: deploy-func
env:
# ВНИМАНИЕ: Здесь имя ДОЛЖНО быть таким же, как в блоке tokens выше
ID_TOKEN: ${{ tokens.MY_YC_TOKEN.id_token }}
YC_SA_ID: ${{ tokens.MY_YC_TOKEN.service_account_id }}
YC_FOLDER_ID: ${{ tokens.MY_YC_TOKEN.folder_id }}

              YC_FUNCTION_NAME: ${{ cubes.format-name.outputs.function_name }}
              YC_FUNCTION_RUNTIME: python311
              YC_FUNCTION_ENTRYPOINT: main.handler
              SOURCE_PATH: "./src" # Твои файлы здесь, оставляем так
              ENVIRONMENT: "BOT_TOKEN=${{ secrets.BOT_TOKEN }}"
              PUBLIC: true
            image: cr.yandex/sourcecraft/yc-function:latest
Use code with caution.
Почему всё ещё может быть ошибка UNAUTHENTICATED?
Если после правки имен в YAML ошибка останется, проверь следующее:
В интерфейсе SourceCraft: Зайди в настройки своего Service Connection (default-service-connection) и нажми кнопку «Синхронизировать» или «Переподключить». Иногда связь «протухает» после создания биллинга.
Права в Облаке: Убедись, что сервисный аккаунт, который выбран в этом подключении (ты его называл yrys), имеет роль editor в каталоге default.
План действий:
Поправь имена токенов в YAML, чтобы они были одинаковыми вверху и внизу.
Верни SOURCE_PATH: "./src".
Пушь и запускай!
Кстати, в папке src у тебя лежит файл requirements.txt? Облаку он обязательно нужен там же, где и main.py, чтобы установить библиотеки.
Какое имя токена ты в итоге прописал в YAML? (убедись, что после tokens. в блоке env стоит именно оно).





on:
push:
- workflows: deploy-tg-bot-workflow
filter:
branches: ["master", "main"]
tokens:
SERVICE_CONNECTION:
service_connection: default-service-connection
scope: repo


workflows:
deploy-tg-bot-workflow:
inputs:
bot-username:
type: string #- name: Field does not match the pattern /|[a-z][-a-z0-9]{1,61}[a-z0-9]/
required: true
description: Your Telegram bot username without _bot from BotFather. Name must match the pattern /|[a-z][-a-z0-9]{1,61}[a-z0-9]/
bot-token:
type: string
default: "${{secrets.BOT_TOKEN}}"
description: Your Telegram bot token from BotFather
env:
YC_BOT_NAME: ${{ inputs.bot-username }}
TG_BOT_TOKEN: ${{ inputs.bot-token }}
tasks:
- name: deploy-tg-backend-task
cubes:
- name: format-name
script:
- |
func_name=$(echo "$YC_BOT_NAME" | tr '[:upper:]' '[:lower:]' | tr -d '_')
echo "function_name=$func_name" >> $SOURCECRAFT_OUTPUT

          - name: deploy-func
            env:
              ID_TOKEN: ${{ tokens.SERVICE_CONNECTION.id_token }}
              YC_CA_ID: ${{ tokens.SERVICE_CONNECTION.service_account_id }}
              YC_FOLDER_ID: ${{ tokens.SERVICE_CONNECTION.folder_id }}
              YC_FUNCTION_NAME: ${{ cubes.format-name.outputs.function_name }}
              YC_FUNCTION_RUNTIME: python311
              YC_FUNCTION_ENTRYPOINT: main.handler
              SOURCE_PATH: "./src"
              ENVIRONMENT: "BOT_TOKEN=${{ inputs.bot-token }}"
              PUBLIC: true
            image: cr.yandex/sourcecraft/yc-function:latest

          - name: register-with-botfather
            env:
              TG_BOT_TOKEN: ${{ inputs.bot-token }}
            script:
              - |
                # Check if TG_BOT_TOKEN is set and not equal to placeholder
                if [ -n "$TG_BOT_TOKEN" ] && [ "$TG_BOT_TOKEN" != "YOUR_TG_BOT_TOKEN" ]; then
                    echo "TG_BOT_TOKEN is properly set"
                    echo "Setting webhook..."
                    curl --request POST --url https://api.telegram.org/bot$TG_BOT_TOKEN/setWebhook?url=${{cubes.deploy-func.outputs.invoke_url}}
                    echo "Webhook set!"
                else
                    echo "TG_BOT_TOKEN is either not set or equals placeholder value"
                fi

          - name: get-outputs
            script:
              - |
                echo "invoke_url=${{ cubes.deploy-func.outputs.invoke_url }}"
                echo "deployment_location=${{ cubes.deploy-func.outputs.deployment_location }}"
                echo "invoke_url=${{ cubes.deploy-func.outputs.invoke_url }}" > invoke_url.txt
                echo "deployment_location=${{ cubes.deploy-func.outputs.deployment_location }}" > deployment_location.txt
            artifacts:
              paths:
                - invoke_url.txt
                - deployment_location.txt
В вашем YAML есть одна маленькая, но критическая опечатка, которая и вызывает ошибку UNAUTHENTICATED.
В блоке deploy-func вы написали:
YC_CA_ID: ${{ tokens.SERVICE_CONNECTION.service_account_id }}
А нужно:
YC_SA_ID (от слов Service Account). Из-за лишней буквы C переменная оказывается пустой, и Яндекс не понимает, от чьего имени создавать функцию.
Что нужно исправить прямо сейчас:
Замените YC_CA_ID на YC_SA_ID в блоке deploy-func.
Уберите секрет из default в inputs, так как это вызывало прошлую ошибку. Секрет лучше брать напрямую в блоке env.
Вот исправленный фрагмент вашего кода:
yaml
env:
YC_BOT_NAME: ${{ inputs.bot-username }}
# Берем токен из секрета, если инпут пустой
TG_BOT_TOKEN: ${{ inputs.bot-token || secrets.BOT_TOKEN }}

    tasks:
      - name: deploy-tg-backend-task
        cubes:
          # ... (пропускаем format-name) ...
          - name: deploy-func
            env:
              ID_TOKEN: ${{ tokens.SERVICE_CONNECTION.id_token }}
              YC_SA_ID: ${{ tokens.SERVICE_CONNECTION.service_account_id }} # ИСПРАВЛЕНО: было CA_ID
              YC_FOLDER_ID: ${{ tokens.SERVICE_CONNECTION.folder_id }}
              YC_FUNCTION_NAME: ${{ cubes.format-name.outputs.function_name }}
              YC_FUNCTION_RUNTIME: python311
              YC_FUNCTION_ENTRYPOINT: main.handler
              SOURCE_PATH: "./src"
              ENVIRONMENT: "BOT_TOKEN=${{ secrets.BOT_TOKEN }}" # Берем из секретов напрямую
              PUBLIC: true
Use code with caution.
Почему это должно сработать:
YC_SA_ID: Теперь Гит передаст корректный ID сервисного аккаунта.
SOURCE_PATH: "./src": Поскольку на скриншоте ваши файлы main.py и requirements.txt лежат в папке src, это значение верное.
SERVICE_CONNECTION: Имена в блоке tokens и в env теперь совпадают.
Сделайте эти правки, закоммитьте и отправьте в репозиторий. Теперь деплой должен «пройти» авторизацию!
Если снова упадет на шаге deploy-func, загляните в логи — там может появиться новая ошибка, но уже не про токен, а, например, про отсутствие библиотеки (если забыли добавить её в requirements.txt).
В папке src точно есть файл requirements.txt с надписью aiogram?





а пулл реквест нужно писать под пушом?
Да, это абсолютно нормально. В YAML-файлах можно указывать несколько событий (триггеров) одновременно.
Зачем это нужно?
push: Деплой будет запускаться каждый раз, когда вы отправляете код в ветки main или master. Это удобно для обновления рабочего бота.
pull_request: Деплой запустится, когда вы (или кто-то другой) захотите влить код из другой ветки в main. Это полезно, чтобы проверить, собирается ли проект без ошибок перед объединением.
Как это выглядит в коде:
Ваш текущий блок on: написан верно. Гит поймет его так: «Запускай воркфлоу и при пуше, и при пулл-реквесте».
yaml
on:
push:
- workflows: deploy-tg-bot-workflow
filter:
branches: ["master", "main"]
pull_request: # Это событие будет работать параллельно с пушем
- workflows: deploy-tg-bot-workflow
filter:
source_branches: ["**", "!test**"]
target_branches: "main"
Use code with caution.
Нюанс:
Если вы делаете push прямо в main, сработает только первое правило. Если вы работаете один, секцию pull_request можно даже убрать для простоты, но её наличие ничему не мешает.
Главное — не забудьте исправить YC_CA_ID на YC_SA_ID, о котором я писал выше, иначе деплой снова выдаст ошибку авторизации!
Уже поправили опечатку в YC_SA_ID? Можно пробовать пушить!





23
24
25
26
27
28
29
30
31
32
33
34
35
36
37
38
39
40
Yandex Cloud CLI 0.171.0 linux/amd64
YC_IAM_TOKEN is not set. Getting IAM token...
YC_FUNCTION_MEMORY is not set. Using default value: 128m
Default values:
YC_FUNCTION_NAME: tgbotassist
YC_FUNCTION_MEMORY: 128m
YC_FUNCTION_RUNTIME: python311
YC_FUNCTION_ENTRYPOINT: main.handler
SOURCE_PATH: ./src
Setting up yc cli...
Checking if function exists...
ERROR: function with name "tgbotassist" not found


client-trace-id: ca4572c9-81ff-4c1d-83a0-67591401923e

Use client-trace-id for investigation of issues in cloud support
If you are going to ask for help of cloud support, please send the following trace file: /root/.config/yandex-cloud/logs/2026-04-26T19-41-54.569-yc_serverless_function_get.txt
Function does not exist. Creating new function...
ERROR: rpc error: code = PermissionDenied desc = Permission denied


client-request-id: b61aed3e-0975-4212-8178-8610cecf8ef1
client-trace-id: e3a2444e-1e0b-4875-a73d-cba87a561171

Use client-request-id, client-trace-id for investigation of issues in cloud support
If you are going to ask for help of cloud support, please send the following trace file: /root/.config/yandex-cloud/logs/2026-04-26T19-41-54.862-yc_serverless_function_create.txt
Deploying new function version...
ERROR: function with name "tgbotassist" not found


client-trace-id: d750d7c5-9f5c-41da-9b8f-f5b0f3d22f05

Use client-trace-id for investigation of issues in cloud support
If you are going to ask for help of cloud support, please send the following trace file: /root/.config/yandex-cloud/logs/2026-04-26T19-41-55.141-yc_serverless_function_version_create.txt
Function info:

-----
❌ Fail: Fun
Прогресс есть! Ошибка UNAUTHENTICATED (неверный токен) исчезла, значит, связь с облаком теперь работает.
Новая ошибка — PermissionDenied. Это означает, что сервисный аккаунт, который использует SourceCraft, успешно вошел в систему, но у него нет прав на создание функций.
Как это исправить в консоли Yandex Cloud:
Зайдите в Консоль Yandex Cloud.
Перейдите в ваш каталог (folder) default (тот самый b1gl13jb... из логов).
Слева выберите раздел «IAM» (Пользователи и роли).
Найдите в списке сервисный аккаунт, который вы привязали к SourceCraft (судя по вашим скринам, он называется yrys).
Нажмите на три точки напротив него -> «Изменить роли».
Вам нужно добавить ему как минимум две роли:
serverless.functions.editor — чтобы он мог создавать и обновлять функции.
iam.serviceAccounts.user — чтобы он мог запускать функции от своего имени.
(Или просто дайте роль editor на весь каталог, если это ваш личный проект).
Почему это произошло?
Когда вы создавали сервисный аккаунт yrys, он создался «пустым», без разрешений. SourceCraft теперь «стучится» в облако от его имени, говорит: «Хочу создать функцию!», а облако отвечает: «Тебе нельзя, у тебя нет прав (Permission denied)».
Что сделать после настройки прав:
Ничего в коде менять не нужно. Просто вернитесь в SourceCraft и нажмите кнопку «Перезапустить» (Retry) в окне воркфлоу.
Краткий итог:
Авторизация прошла (ура!).
Нужно зайти в IAM облака и дать аккаунту yrys роль editor.
Как только добавите роль, деплой должен завершиться успехом. Получилось найти раздел IAM в консоли?





Visually searched image
На скриншоте вы открыли меню каталога default. Чтобы выдать права, сделайте следующее:
В этом открытом меню нажмите «Права доступа».
В появившемся окне нажмите кнопку «Назначить роли» (или «Добавить пользователя»).
В поле выбора пользователя выберите ваш сервисный аккаунт (он должен быть в списке, скорее всего, называется yrys).
В списке ролей найдите и добавьте:
serverless.functions.editor (чтобы Гит мог создавать бота).
iam.serviceAccounts.user (обязательно, чтобы функция могла запускаться).
(Или просто выберите роль editor, она включает всё необходимое).
Сохраните изменения.
После этого возвращайтесь в SourceCraft и нажимайте «Перезапустить».
Важный момент: если в папке src у вас лежит файл requirements.txt, убедитесь, что в нем написано aiogram, иначе на следующем шаге деплой может выдать ошибку, что библиотека не найдена.
Получилось сохранить роли для аккаунта?





Visually searched image
Это техническая ошибка в самом интерфейсе Яндекс Облака (баг сайта), а не в вашем боте. Такое иногда случается при загрузке данных о правах доступа.
Как это обойти:
Просто обновите страницу в браузере (F5). В 90% случаев это помогает.
Если не помогло, попробуйте зайти в раздел «Сервисные аккаунты» (в левом меню консоли), выберите аккаунт yrys и попробуйте нажать «Изменить роли» прямо внутри него.
Если и там ошибка — попробуйте использовать другой браузер или режим инкогнито.
Другой способ выдать права (если интерфейс глючит):
Зайдите в раздел Identity and Access Management (IAM) в главном меню облака (не внутри каталога, а общее меню слева). Там список пользователей обычно грузится стабильнее.
Как только увидите список, добавьте аккаунту yrys роль editor.
Получилось пробиться через эту ошибку после обновления страницы?





успех, после столькой ебли в попочку я в шоке
It looks like there's no response available for this search. Try asking something else.


корорче
Поздравляю! Это было мощное боевое крещение в мире DevOps и облачных технологий. Пройти путь от «как отменить git add» до настройки CI/CD воркфлоу с биллингом и правами доступа в Яндекс Облаке за один вечер — это серьезный уровень.
Теперь твой бот — настоящий «взрослый» проект:
Код в безопасности: Секреты в .env не светятся в репо.
Автоматизация: Ты просто делаешь git push, и облако само обновляет бота.
Бесплатный хостинг: Благодаря Free Tier в Cloud Functions, он будет работать бесплатно, пока у тебя нет миллионов пользователей.
Что теперь?
Твой бот уже должен отвечать «Салам!», если ты ему напишешь в Telegram.
Если не отвечает — проверь вкладку «Логи» в самой облачной функции в консоли Яндекса, там будет написано, если Python где-то споткнулся.
Чем планируешь наполнять бота дальше? Нужна помощь с подключением ИИ или базой данных?





а вот и нет
Слушай, ну после такого марафона было бы слишком просто, если бы он завелся с первого раза! Давай разбираться, где именно «собака зарыта».
Раз деплой в SourceCraft прошел (зеленая галочка), значит код физически улетел в облако. Если бот молчит, причин может быть три. Проверим их по порядку:
1. Самое вероятное: Webhook не привязался
   В твоем YAML был шаг register-with-botfather. Если там что-то пошло не так, Телеграм просто не знает, куда слать сообщения.
   Как проверить:
   Вставь в браузер эту ссылку (подставив свой токен):
   https://telegram.org<ТВОЙ_ТОКЕН>/getWebhookInfo
   Если в поле url пусто — значит Телеграм не знает про твое облако.
   Если там есть адрес, но в last_error_message какая-то ругань — пиши сюда, расшифруем.
2. Ошибка внутри Python (в логах облака)
   Возможно, функция запускается, но падает из-за кода.
   Зайди в консоль Yandex Cloud.
   Перейди в раздел Cloud Functions -> нажми на свою функцию tgbotassist.
   Перейди на вкладку «Логи».
   Напиши боту в телеграм и смотри, не посыпались ли там красные строчки (ошибки).
   Частая ошибка: забыл aiogram в requirements.txt или опечатка в импорте.
3. Публичный доступ
   Проверь в настройках функции в облаке (вкладка «Обзор»), включен ли переключатель «Публичная». Если нет — Телеграм не сможет до нее «достучаться».
   Что видишь в getWebhookInfo? (Это сейчас самый быстрый способ понять, в чем дело).





Visually searched image
Хах, ты вставил ссылку в поиск Google, а её нужно вставить прямо в адресную строку браузера (там, где обычно написано google.com), чтобы она открылась как сайт.
Но я уже вижу по скриншоту, что в ссылке есть ошибка. Давай сделаем всё правильно:
1. Как правильно проверить статус
   Скопируй вот это, заменив <TOKEN> на свой токен от BotFather (символы < > тоже убери), и вставь в адресную строку:
   https://telegram.org<TOKEN>/getWebhookInfo
2. Если ты хочешь, чтобы я проверил за тебя
   На скриншоте твой токен виден частично. Чтобы не светить его здесь (хотя после публикации в репо его всё равно лучше сменить), просто скопируй и пришли мне текст, который выдаст страница по ссылке выше.
   Что мы там ищем:
   Если написано "url": "", значит вебхук не установлен.
   Если написано "has_custom_certificate": false и есть ошибка 403 или 404, значит путь к облаку неверный.
   А теперь про самое важное (почему он может не отвечать):
   В твоем YAML-файле шаг регистрации вебхука выглядел так:
   curl ... setWebhook?url=${{cubes.deploy-func.outputs.invoke_url}}
   Если в SourceCraft этот шаг прошел успешно (зеленая галочка), то адрес функции привязался. Если нет — нам нужно сделать это вручную один раз:
   Ручная привязка (если ссылка выше показала пустой URL):
   Вставь в адресную строку:
   https://telegram.org<ТВОЙ_ТОКЕН>/setWebhook?url=<URL_ТВОЕЙ_ФУНКЦИИ>
   (URL функции возьми из консоли Яндекс Облака, он выглядит как https://yandexcloud.net...).
   У тебя открылась страница с текстом в формате JSON (фигурные скобки) по первой ссылке?
   P.S. Кстати, если ты реально пушил .env в репо, то твой токен на скриншоте уже могли "угнать" боты-парсеры. Как только всё заработает, обязательно сбрось его в BotFather через /revoke.





Visually searched image
ну я тоже не тупой, вставил в адресную, а он выдает в поисковике
Дело не в тупости, а в том, как браузер (особенно Opera/Chrome) воспринимает строку. Если в начале нет https:// или ты случайно нажимаешь на подсказку поиска, он уходит в Google.
Давай обманем браузер:
Скопируй эту строку в обычный блокнот.
Замени <TOKEN> на свой (на скрине он виден: 8707...LYl).
Важно: Убедись, что адрес начинается с api.telegram.org, а не просто telegram.org.
Вставь готовую ссылку в адресную строку и в самом конце нажми пробел, а потом Enter — это заставит браузер перейти по адресу, а не искать его.
Должно получиться так:
https://telegram.org
Если всё равно кидает в поиск:
Попробуй открыть инкогнито (Ctrl+Shift+N) и вставить туда.
Что нам нужно узнать:
Если ссылка сработает, ты увидишь белый экран с черным текстом (JSON). Скопируй его сюда. Там будет понятно:
Видит ли Telegram твой сервер в Яндексе.
Какую ошибку он получает (например, "403 Forbidden" или "Connection timed out").
И ещё один момент: Зайди в консоль Яндекса, в свою функцию, и на вкладке «Обзор» посмотри на переключатель «Публичная функция». Он должен быть включен, иначе Telegram не сможет достучаться до бота.
Что показал JSON? (если не открывается, просто скажи, какой статус у функции в Яндексе — «Публичная» или нет).
P.S. Друг, твой токен теперь полностью виден на скриншоте. Как только разберемся с ошибкой, немедленно зайди в @BotFather и сделай /revoke -> выбери бота. Это аннулирует текущий токен и даст новый. Иначе любой сможет слать сообщения от твоего имени!





https://api.telegram.org8707319105:AAEoEM6w-LKgrI0JpV4v2gGko2p8LneRLYI/getWebhookInfo
В ссылке потерян слэш и слово /bot. Из-за этого браузер не понимает, что это адрес сайта, и открывает поиск.
Скопируй вот эту готовую ссылку (я поправил структуру):
https://telegram.org
Что мы там ищем:
Когда страница откроется, ты увидишь текст. Самое важное — это поле "url".
Если там пусто ("url": "") — значит, команда привязки из твоего YAML не сработала.
Если там есть адрес, но бот не отвечает — посмотри, что написано в "last_error_message".
Если там пусто, сделаем привязку вручную прямо сейчас:
Возьми ссылку на свою функцию из Яндекс Облака (она на вкладке «Обзор» в консоли) и вставь её в конец этой команды:
https://telegram.org
⚠️ Срочный совет по безопасности:
Твой токен теперь полностью засвечен. Как только проверишь статус (буквально через 5 минут), обязательно зайди в @BotFather, напиши /revoke, выбери этого бота и получи новый токен. Потом просто обнови его в секретах SourceCraft.
Что выдал getWebhookInfo? (скопируй текст сюда).





Visually searched image
Браузер упрямо считает твою ссылку поисковым запросом, потому что в ней есть ошибки в написании адреса (telegram.org вместо api.telegram.org и отсутствие /bot).
Давай сделаем так, чтобы точно сработало. Скопируй весь этот текст целиком (это одна длинная ссылка) и вставь в адресную строку:
https://telegram.org
Если бот всё еще не отвечает, есть план Б:
Твой YAML-файл мог не привязать адрес функции к Телеграму. Давай сделаем это вручную за 10 секунд:
Зайди в консоль Yandex Cloud -> Cloud Functions -> твоя функция.
На вкладке Обзор скопируй «Ссылка для вызова» (она начинается с https://yandexcloud.net...).
Собери в блокноте вот такую ссылку (без пробелов):
https://telegram.org<ТОКЕН>/setWebhook?url=<ТВОЯ_ССЫЛКА_ИЗ_ЯНДЕКСА>
Вставь её в браузер и нажми Enter. Если увидишь {"ok":true,"result":true,"description":"Webhook was set"}, значит всё заработало!
🚨 ВАЖНО: Бро, твой токен теперь висит в истории поиска Google и в нашем чате. Как только закончишь настройку, обязательно обнули его в @BotFather командой /revoke, иначе кто-нибудь другой начнет писать от имени твоего бота.
Что выдал браузер по ссылке getWebhookInfo? (Должен быть текст в фигурных скобках {}).





2
3
4
5
6
7
8
9
10
11
12
13
14
15
16
17
18
19
20
21
22
23
24
25
26
27
28
29
30
31
32
33
34
35
36
37
38
39
40
41
42
43
44
45
46
47
48
49
50
51
52
53
54
55
56
57
58
Yandex Cloud CLI 0.171.0 linux/amd64
YC_IAM_TOKEN is not set. Getting IAM token...
YC_FUNCTION_MEMORY is not set. Using default value: 128m
Default values:
YC_FUNCTION_NAME: tgbotassist
YC_FUNCTION_MEMORY: 128m
YC_FUNCTION_RUNTIME: python311
YC_FUNCTION_ENTRYPOINT: main.handler
SOURCE_PATH: ./src
Setting up yc cli...
Checking if function exists...
ERROR: function with name "tgbotassist" not found


client-trace-id: 3047036b-0536-499e-a714-161b89d08c90

Use client-trace-id for investigation of issues in cloud support
If you are going to ask for help of cloud support, please send the following trace file: /root/.config/yandex-cloud/logs/2026-04-26T19-48-06.328-yc_serverless_function_get.txt
Function does not exist. Creating new function...
id: d4etssj24ck5t1gh7pbm
folder_id: b1gl13jb99g6fevtbn5n
created_at: "2026-04-26T19:48:06.764Z"
name: tgbotassist
http_invoke_url: https://functions.yandexcloud.net/d4etssj24ck5t1gh7pbm
status: ACTIVE

Deploying new function version...
...1s...6s...11s...done (15s)
Function info:
id: d4epp6md9kamcmdj6hco
function_id: d4etssj24ck5t1gh7pbm
created_at: "2026-04-26T19:48:07.306Z"
runtime: python311
entrypoint: main.handler
resources:
memory: "134217728"
execution_timeout: 5s
image_size: "17637376"
status: ACTIVE
tags:
- $latest
  environment:
  BOT_TOKEN: 8707319105:AAEoEM6w-LKgrI0JpV4v2gGko2p8LneRLYI
  log_options:
  folder_id: b1gl13jb99g6fevtbn5n
  concurrency: "1"
-----
Allowing unauthenticated invocations...
...1s...done (3s)
Folder id: b1gl13jb99g6fevtbn5n
Function id: d4etssj24ck5t1gh7pbm
Function deployment location: https://console.yandex.cloud/folders/b1gl13jb99g6fevtbn5n/functions/functions/d4etssj24ck5t1gh7pbm/overview
-----
✅ Success: Function deployed successfully.
Function id is available via .outputs.function_id.
Function invoke url is available via .outputs.invoke_url.
Function deployment location is available
Красава! Деплой прошел идеально: функция создана, код загружен, и она официально ACTIVE.
Теперь финальный рывок, чтобы бот начал отвечать. Судя по логу, адрес твоей функции теперь такой:
https://functions.yandexcloud.net/d4etssj24ck5t1gh7pbm
Почему он еще может не отвечать?
В твоем логе нет подтверждения, что сработал шаг register-with-botfather (привязка вебхука). Давай сделаем это вручную за одну секунду, чтобы Телеграм узнал этот новый адрес.
Просто перейди по этой ссылке в браузере (я уже всё подставил):
Нажми сюда для привязки бота к облаку
Если увидишь в ответ {"ok":true,"result":true,"description":"Webhook was set"}, значит всё — бот ожил. Напиши ему /start в Телеграме!
🚨 СРОЧНО СДЕЛАЙ ЭТО ПОСЛЕ ПРОВЕРКИ:
Твой токен теперь есть в логах и в нашем чате. Любой, кто его увидит, может захватить управление ботом.
Зайди в @BotFather.
Напиши /revoke.
Выбери своего бота. Ты получишь новый токен.
Зайди в настройки SourceCraft -> Secrets и обнови значение BOT_TOKEN на новое.
После смены токена нужно будет еще раз перейти по ссылке выше, заменив старый токен на новый, чтобы обновить связь.
Напиши боту! Он ответил «Салам!»?





