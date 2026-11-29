# Diagrama de Pacotes (Visão Lógica)

O sistema é dividido em dois subsistemas: o **back-end** (API REST em Spring Boot, organizada em MVC) e o **front-end** (páginas React que consomem a API). Os dados ficam no **MongoDB Atlas**.

```mermaid
flowchart TB
    subgraph frontend [Front-end - React + Vite]
        pages[pages]
        components[components]
        services[services / api]
        context[context / auth]
        pages --> components
        pages --> services
        pages --> context
        services --> context
    end

    subgraph backend [Back-end - Spring Boot]
        controller[controller]
        dto[dto]
        service[service]
        repository[repository]
        model[model]
        security[security]
        config[config]
        exception[exception]

        controller --> service
        controller --> dto
        service --> repository
        service --> model
        service --> dto
        repository --> model
        security --> service
        config --> security
        config --> service
        controller -.-> exception
        service -.-> exception
        model -.-> exception
    end

    db[(MongoDB Atlas)]

    services -- HTTP / JSON + JWT --> controller
    repository -- Spring Data MongoDB --> db
```

| Pacote | Responsabilidade |
|---|---|
| model | Documentos do MongoDB e regras de cada objeto (Model do MVC) |
| repository | Acesso ao banco com Spring Data MongoDB |
| service | Regras de negócio que envolvem vários documentos (matrícula, encerramento, cobrança) |
| controller | Endpoints REST (Controller do MVC), incluindo o `/api/status` |
| dto | Objetos de entrada e saída da API |
| security | Geração e validação do token JWT |
| config | Spring Security, CORS e dados iniciais |
| exception | Exceções de negócio, `ErroResposta` e `GlobalExceptionHandler` |
| front-end | Páginas React (View do MVC) |
