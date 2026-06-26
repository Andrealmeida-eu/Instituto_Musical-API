# 🎼 Instituto Musical Alan Godoy - API

API REST desenvolvida para gestão completa de uma escola de música, incluindo alunos, aulas, progresso acadêmico, financeiro e autenticação.

> ⚠️ **Aviso:** Este projeto é uma versão anonimizada e adaptada de um sistema real, utilizado para fins de portfólio e demonstração técnica.

---

## 🚀 Visão Geral

A API foi projetada para simular um sistema real de gestão escolar musical, permitindo controle completo de:

* 👨‍🎓 **Alunos e matrículas**
* 🎼 **Aulas e agenda**
* 📈 **Progresso de aprendizado**
* 💰 **Mensalidades e financeiro**
* 🔐 **Autenticação e usuários**
* 📚 **Conteúdo programático** (disciplinas, tópicos, instrumentos)

O sistema segue uma arquitetura modular baseada em domínio, facilitando escalabilidade e manutenção.

---

### 📌 Destaques

* Separação clara entre regras de negócio e camadas de transporte.
* Uso de DTOs para segurança e padronização de API.
* Converters para isolamento de domínio.

---

## 🛠️ Tecnologias Utilizadas

* **Backend:**
    * Java
    * Spring Boot (Web, Data JPA/Hibernate, Validation, Security)
* **Build:**
    * Gradle
* **Banco de Dados:**
    * PostgreSQL (Recomendado)
    * SQL (Backup incluso no projeto)
* **Infraestrutura:**
    * Docker & Docker Compose

---

## 📦 Estrutura de Domínios

* 👨‍🎓 **Alunos**
    * Cadastro e gerenciamento de alunos
    * Histórico de aulas
    * Relacionamento com professores
* 🎼 **Aulas**
    * Agendamento e controle de aulas
    * Relatórios de aula
    * Reposição de aulas
* 📈 **Progresso**
    * Controle de evolução do aluno
    * Progresso por disciplina e tópico
    * Resumos de desempenho
* 💰 **Financeiro**
    * Mensalidades
    * Controle de receitas e despesas
    * Histórico financeiro
* 📚 **Conteúdo Programático**
    * Disciplinas, tópicos e instrumentos
* 🔐 **Autenticação**
    * Usuários e controle de acesso
    * Perfis (baseado em DTOs e serviços de auth)

---

## 📊 Diferenciais Técnicos

* Arquitetura modular baseada em domínio (DDD leve).
* Separação clara entre camadas (`Controller` / `Service`  / `Repository` /`DTO` / `Converter`).
* Uso de DTOs para segurança e controle de payload.
* Estrutura escalável para múltiplos módulos.
* Containerização com Docker.
* Base preparada para evolução para microsserviços.


