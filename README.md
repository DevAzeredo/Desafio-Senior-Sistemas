# Sistema de Gestão de Hóspedes para Hotel

Este projeto é um sistema para gestão de hóspedes em um hotel, desenvolvido como parte do desafio técnico da Senior Sistemas. A aplicação permite realizar a gestão completa de hóspedes, incluindo reservas, check-in, checkout e cancelamento.

## Funcionalidades

- Cadastro e gestão de hóspedes (nome, documento, telefone)
- Busca de hóspedes por nome, documento e telefone
- Localização de hóspedes atualmente no hotel
- Localização de hóspedes com reservas pendentes de check-in
- Gestão de reservas
- Realização de check-in, checkout e cancelamento
- Cálculo automático de diárias e taxas adicionais

## Regras de Negócio Implementadas

- Diárias de segunda à sexta-feira: R$ 120,00
- Diárias em finais de semana: R$ 180,00
- Taxa adicional para uso de vaga de estacionamento:
  - Segunda à sexta-feira: R$ 15,00
  - Finais de semana: R$ 20,00
- Horário de check-in: a partir das 14h00
- Horário de checkout: até as 12h00
- Taxa adicional de 50% do valor da diária para checkout após o horário limite

## Tecnologias Utilizadas

### Backend
- Java 11+
- Spring Boot
- PostgreSQL
- REST API

### Frontend
- Angular 14+
- Angular Material
- TypeScript
- SCSS

### Infraestrutura
- Docker
- Docker Compose
- Nginx (para servir o frontend)

## Requisitos

Para executar este projeto, você precisará ter instalado:

- Docker
- Docker Compose

## Como Executar

1. Clone o repositório:
   ```
   git clone https://github.com/DevAzeredo/Desafio-Senior-Sistemas.git
   cd Desafio-Senior-Sistemas
   ```

2. Inicie os containers com Docker Compose:
   ```
   docker compose up --build
   ```

3. Acesse a aplicação:
   - Frontend: http://localhost:4200
   - API Backend: http://localhost:8080

## Estrutura do Projeto

- `/backend`: Código fonte da API REST em Java/Spring Boot
- `/frontend`: Código fonte da aplicação Angular
- `docker-compose.yml`: Configuração dos serviços (banco de dados, backend e frontend)

## Testes

O projeto inclui testes unitários tanto no backend quanto no frontend para validar os requisitos funcionais e regras de negócio.

### Executando Testes do Backend

```bash
cd backend
./mvnw test
```

### Executando Testes do Frontend

```bash
cd frontend
npm test
```

## Endpoints da API

Para testar os endpoints da API, você pode importar a collection do Postman incluída neste projeto.

O arquivo da collection se chama `Desafio técnico Senior Sistemas.postman_collection.json` e está na raiz do diretório.

### Como usar a collection do Postman:
1.  Abra o Postman.
2.  Clique em `Import` no canto superior esquerdo.
3.  Selecione o arquivo `Desafio técnico Senior Sistemas.postman_collection.json`.
4.  Após a importação, uma nova collection chamada "Desafio técnico Senior Sistemas" aparecerá.
5.  Antes de executar as requisições, configure a variável de ambiente `{{baseUrl}}` do Postman com o valor `http://localhost:8080`

## Autor

André Azeredo

--

Projeto desenvolvido como parte do desafio técnico para a Senior Sistemas.