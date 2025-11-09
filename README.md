# Deep Research Agent (Kotlin)

A lightweight Kotlin-based CLI agent that sends research questions to OpenAI's GPT-4 and returns structured responses with token usage reporting. Designed for JetBrains internship tasks and extensible for future evaluation, batch processing, and retrieval-augmented generation.

## Features

- 🔍 Ask any research question via command-line
- 🧠 Powered by GPT-4 (configurable)
- 📊 Token usage reporting (prompt, completion, total)
- 📁 Optional logging to `agent_log.txt`
- ⚡ Fast, asynchronous HTTP requests via OkHttp
- 🛠 Built with Gradle and Kotlin

## Usage

### 1. Build the project

```bash
./gradlew build
```

### 2. Run with a question

```bash
gradlew run --args="What are the latest trends in AI agents?"
```

Or use the compiled JAR:

```bash
java -cp build/libs/deep-research-agent.jar MainKt "What are the latest trends in AI agents?"
```

### 3. API Key

The API Key for connecting to ChatGPT-API was provided by JetBrains for the purpose of this task.

## Credits

Built by [Trong Phat Vo]{https://github.com/peteVo} for the JetBrains internship task. Possible using Kotlin, OkHttp and OpenAI ChatGPT.

## License

MIT — feel free to fork, extend, and adapt.