# Autonomous Multi-Agent Research & Fact-Checking Assistant

An enterprise-grade, multi-agent AI system built with **Java 21**, **Spring Boot 3**, and **LangChain4j**, coupled with a **React/TypeScript** frontend. 

This system orchestrates a workflow of specialized AI agents (Research, Fact-Check, and Summarize) to autonomously crawl the web, verify claims, and generate highly accurate, citation-backed Markdown reports.

## 🏗️ Architecture

- **Backend:** Java 21, Spring Boot 3, LangChain4j, Virtual Threads (Project Loom)
- **Frontend:** React 18, TypeScript, Vite, Tailwind CSS
- **Database:** PostgreSQL (Job state and Final Reports)
- **Cache / State:** Redis (Ephemeral agent workflow state)
- **Vector Store:** ChromaDB (Semantic chunking of scraped data)
- **Deployment:** Docker & Docker Compose

## 🚀 Features

- **Multi-Agent Orchestration:** Agents collaborate via a directed acyclic graph (DAG) state machine.
- **Dynamic Model Selection:** Hot-swap between OpenAI (GPT-4o) and Local Models (Ollama/Llama 3).
- **Fact-Checking Engine:** Built-in verification step prevents LLM hallucinations.
- **Real-Time Streaming:** Server-Sent Events (SSE) push live agent state updates to the React UI.
- **Clean Architecture:** Domain-Driven Design principles ensuring robust separation of concerns.

## 🛠️ Prerequisites

- [Docker](https://docs.docker.com/get-docker/) & Docker Compose
- (Optional) [Ollama](https://ollama.com/) running locally if using local models.

## 📦 Deployment Instructions

1. **Clone the repository:**
   ```bash
   git clone [https://github.com/your-org/research-assistant.git](https://github.com/your-org/research-assistant.git)
   cd research-assistant