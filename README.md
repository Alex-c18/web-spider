# Курсовая работа: загрузка HTML-страниц и связанных ресурсов
Авторы: Володина Софья и Горностаев Александр

Проект для Java 21 и Visual Studio Code. Внешние библиотеки не требуются.

## Назначение
Сервер предоставляет исходные файлы из `server_pages`. Графический клиент получает начальную HTML-страницу по TCP, находит ссылки, рекурсивно скачивает связанные HTML-страницы, CSS и статические ресурсы, после чего отправляет каждый скачанный файл обратно серверу. Сервер проверяет путь и размер и сохраняет файлы в `uploaded_pages`, сохраняя структуру каталогов.

Поддерживаются HTML `href`, `src`, `poster`, `data`, `srcset`, CSS `url(...)` и `@import`. Внешние URL и схемы `data:`, `javascript:`, `mailto:` и подобные игнорируются. JavaScript не исполняется.

## Требования
- JDK 21 или новее
- Visual Studio Code
- Microsoft Extension Pack for Java
- PowerShell для запуска `.ps1`

## Запуск в VS Code
Открой папку проекта целиком.

Терминал 1 — сервер:
```powershell
.\run-server.ps1
```

Терминал 2 — клиент:
```powershell
.\run-client.ps1
```

Если PowerShell запрещает запуск скриптов:
```powershell
powershell -ExecutionPolicy Bypass -File .\run-server.ps1
powershell -ExecutionPolicy Bypass -File .\run-client.ps1
```

В клиенте по умолчанию:
- сервер: `localhost`
- порт: `8080`
- начальная страница: `index.html`

Нажмите «Начать загрузку». Результат появится в `uploaded_pages`.

## Ручная компиляция
```powershell
New-Item -ItemType Directory -Force out
$files = Get-ChildItem .\src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $files
java -cp out coursework.server.Server
```
В другом терминале:
```powershell
java -cp out coursework.client.ClientMain
```

## Архитектура
- Model: `Resource`, `HtmlResource`, `CssResource`, `BinaryResource`, `CrawlRequest`, `CrawlResult`.
- View: `MainWindow` (Swing).
- Controller: `MainController`.
- Services: `CrawlerService`, `HtmlParserService`, `CssParserService`, `LinkResolver`, `NetworkClient`.
- Server: `Server`, `ClientHandler`, `FileStorageService`.

ООП:
- инкапсуляция — закрытые поля и проверка данных при создании моделей;
- наследование — конкретные типы ресурсов наследуются от `Resource`;
- полиморфизм — `CrawlerService` вызывает `extractLinks` через базовый тип `Resource`.

Многопоточность:
- сервер использует `ExecutorService` для одновременной обработки подключений;
- клиент использует `SwingWorker`, поэтому загрузка не блокирует интерфейс.

## Протокол
- `PING` — проверка доступности.
- `GET + относительный путь` — получение файла из `server_pages`.
- `PUT + относительный путь + длина + байты` — передача в `uploaded_pages`.

## Важное замечание по распределению логики
Индивидуальное задание № 4 описывает обход страниц на стороне клиента и последующую отправку файлов серверу. Общие требования рабочей программы также говорят о серверной бизнес-логике. Данная версия следует последовательности индивидуального задания № 4: клиент выполняет обход, а сервер предоставляет исходные файлы, валидирует запросы и отвечает за безопасное хранение. Если преподаватель требует перенести сам алгоритм обхода на сервер, это нужно отдельно согласовать.
