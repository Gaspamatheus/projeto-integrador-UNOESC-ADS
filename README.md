# Manutenção de Maquinários Agrícolas

Aplicação CRUD em **Java + Spring Boot + MySQL** para registrar e acompanhar as manutenções das
máquinas agrícolas de uma propriedade rural: cadastro de equipamentos, peças, estoque e usuários,
abertura e acompanhamento das manutenções, horas de operação, notificações e relatório por período.

O projeto tem duas partes, entregues juntas:

- **API REST** (Spring Boot), documentada no Swagger, com todas as regras de negócio;
- **App web PWA** (React), simples de usar no celular e no computador, que pode ser instalado na
  tela inicial e funciona sem internet. Ele já vem compilado dentro da API: basta subir o Spring.

Projeto Integrador — Unoesc.

## Tecnologias

| Item | Versão / uso |
|---|---|
| Java | 17 ou superior |
| Spring Boot | 3.5.16 (Web, Data JPA, Validation) |
| Banco de dados | MySQL 8 (driver `mysql-connector-j`) |
| ORM | Hibernate 6 (via Spring Data JPA) |
| Gerenciador de dependências | Maven (com Maven Wrapper: não precisa instalar o Maven) |
| Documentação da API | springdoc-openapi 2.8.17 (Swagger UI) |
| Senhas | BCrypt (`spring-security-crypto`) |
| Testes da API | JUnit 5, Mockito, MockMvc, AssertJ, H2 em memória |
| App web | React 18, React Router 6, Vite 5 |
| PWA | vite-plugin-pwa (service worker Workbox, manifesto, ícones) |
| Modo offline | IndexedDB (biblioteca `idb`) para a fila de lançamentos |
| Testes do app | Vitest, Testing Library, fake-indexeddb |

## Como executar

### 1. Pré-requisitos

- JDK 17+ instalado (`java -version`)
- MySQL 8 rodando em `localhost:3306`

### 2. Configurar o acesso ao MySQL

Por padrão a aplicação usa usuário `root` e senha `root`. Se o seu MySQL usa outra senha, defina as
variáveis de ambiente antes de rodar (ou altere `src/main/resources/application.properties`):

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "sua_senha"
```

O banco `manutencao_maquinas` **é criado automaticamente** na primeira execução, e as tabelas são
geradas pelo Hibernate a partir das entidades (`spring.jpa.hibernate.ddl-auto=update`).

### 3. Subir a aplicação

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

### 4. Abrir o app e a documentação

| O quê | Endereço |
|---|---|
| App web (PWA) | <http://localhost:8080> |
| Swagger UI | <http://localhost:8080/swagger-ui.html> |
| OpenAPI (JSON) | <http://localhost:8080/v3/api-docs> |
| API REST | `http://localhost:8080/api/...` |

O app já está compilado em `src/main/resources/static`, então **não é preciso ter Node.js** para usá-lo.
Pelo Swagger também é possível executar todas as operações do CRUD.

### Dados de exemplo

Na primeira execução (banco vazio) a aplicação cadastra dados para demonstração: 5 usuários,
4 equipamentos, 5 peças, 4 registros de horas e 3 manutenções (uma concluída, uma em andamento e uma aberta).
Para desligar, use `DADOS_EXEMPLO=false`.

| Usuário | Perfil | E-mail | Senha |
|---|---|---|---|
| Carla Mendes | GESTOR | carla.mendes@fazenda.com | gestor123 |
| João Pereira | OPERADOR (OP-001) | joao.pereira@fazenda.com | operador123 |
| Ana Souza | OPERADOR (OP-002) | ana.souza@fazenda.com | operador123 |
| Roberto Lima | MECANICO (MEC-2024-001) | roberto.lima@fazenda.com | mecanico123 |
| Fernanda Rocha | MECANICO (MEC-2024-002) | fernanda.rocha@fazenda.com | mecanico123 |

Na tela de login do app, o item **Contas de exemplo** preenche o e-mail e a senha de um gestor,
de um mecânico ou de um operador.

> **Sobre o login:** é um login de *identificação*. `POST /api/auth/login` confere o e-mail e a senha
> (hash BCrypt) e devolve o usuário, que o app usa para montar o menu do perfil, preencher o solicitante
> e o operador e mostrar as notificações certas. Não há token: a API continua aberta (o Swagger funciona
> sem autenticação), porque segurança/autorização ficou fora do escopo deste trabalho.

## App web (PWA)

Feito para ser **simples de usar no campo e na oficina**: botões grandes, menu embaixo no celular
(lateral no computador), tema verde com modo escuro automático e mensagens de erro da API mostradas
ao lado de cada campo.

### O que cada perfil vê

| Perfil | Menu | O que pode fazer |
|---|---|---|
| **Gestor** | Início, Manutenções, Equipamentos, Peças, Horas, Pessoas, Relatório, Avisos | Tudo: cadastros, designar mecânico, mudar status, itens, relatório imprimível |
| **Mecânico** | Início, Manutenções, Equipamentos, Peças, Avisos | Vê todas as manutenções (as dele em destaque), **assume** as que estão sem mecânico, inicia, lança peças e serviços, conclui ou cancela as suas; consulta o estoque |
| **Operador** | Início, Solicitações, Horas, Equipamentos, Avisos | **Solicita manutenção** e **lança horas** de operação (também sem internet); acompanha as próprias solicitações |

A tela **Início** de cada perfil resume o que importa: para o gestor, manutenções abertas, máquinas
paradas e peças em falta; para o mecânico, as manutenções dele e as que aguardam um mecânico; para o
operador, dois botões grandes ("Solicitar manutenção" e "Lançar horas") e o histórico dele.

### Funciona sem internet

- As telas ficam guardadas no aparelho (service worker): o app abre mesmo sem sinal.
- As consultas à API ficam em cache (*NetworkFirst*): sem internet, aparecem os últimos dados vistos.
- **Lançar horas** e **Solicitar manutenção** sem internet guardam o lançamento numa fila no aparelho
  (IndexedDB). A fila é enviada sozinha quando a conexão volta (e a cada minuto, enquanto houver pendências).
- Cada lançamento leva um `idCliente` (UUID). Se o mesmo lançamento chegar duas vezes, a API devolve o
  registro já gravado em vez de duplicar (coluna `id_cliente`), então as horas nunca são somadas duas vezes.
- Se a API recusar um lançamento (ex.: o equipamento foi inativado nesse meio tempo), ele aparece em
  **Pendências** com a mensagem do servidor, para tentar de novo ou descartar.

### Instalar no celular

Abra o endereço do app no navegador do celular (na mesma rede, use o IP do computador, ex.:
`http://192.168.0.10:8080`). No Android/Chrome aparece o botão **Instalar**; no iPhone, toque em
**Compartilhar → Adicionar à Tela de Início**. A instalação completa como PWA exige HTTPS ou `localhost`.

### Desenvolvimento do app (opcional)

Só é necessário para alterar o app. Requer Node.js 18+.

```powershell
cd app
npm install
npm run dev      # app em http://localhost:5173, repassando /api para o Spring na porta 8080
npm test         # testes do app (Vitest)
npm run build    # gera o app em ../src/main/resources/static (servido pelo Spring)
```

## Testes

### API

```powershell
.\mvnw.cmd test
```

Os testes usam um banco **H2 em memória** (modo MySQL), então rodam sem o MySQL ligado. São 28 testes:

| Classe | Tipo | O que valida |
|---|---|---|
| `ModeloDominioTest` | Unitário | Custo total da manutenção, baixa/devolução de estoque, estoque baixo, horímetro, fluxo de status |
| `ManutencaoServiceTest` | Unitário (Mockito) | Abertura, transições de status, liberação do equipamento, devolução de peças, notificações |
| `EquipamentoControllerIntegrationTest` | Integração (MockMvc + H2) | CRUD completo de equipamentos, erros 400, 404 e 409 |
| `FluxoManutencaoIntegrationTest` | Integração (MockMvc + H2) | Fluxo de ponta a ponta: cadastros → manutenção → itens → status → notificações → relatório |
| `AppWebIntegrationTest` | Integração (MockMvc + H2) | Login (200, senha errada 401, usuário inativo 401), edição sem senha, reenvio offline sem duplicar (`idCliente`), telas do app encaminhadas ao `index.html` |
| `ManutencaoMaquinasApplicationTests` | Integração | Contexto do Spring sobe e o Swagger/OpenAPI é publicado |

### App web

```powershell
cd app
npm test
```

São 26 testes (Vitest): cliente da API (URLs, erros por campo, sem conexão), fila offline (guardar,
reenviar na ordem com o mesmo `idCliente`, falhas), formatação de datas e moeda, tela de login e
rotas/menus por perfil.

## Modelo de dados (DER)

```mermaid
erDiagram
    USUARIO ||--o| OPERADOR : "é um"
    USUARIO ||--o| MECANICO : "é um"
    USUARIO ||--o{ MANUTENCAO : "solicita"
    USUARIO ||--o{ NOTIFICACAO : "recebe"
    OPERADOR ||--o{ REGISTRO_HORAS_OPERACAO : "informa"
    EQUIPAMENTO_AGRICOLA ||--o{ REGISTRO_HORAS_OPERACAO : "acumula"
    EQUIPAMENTO_AGRICOLA ||--o{ MANUTENCAO : "recebe"
    MECANICO |o--o{ MANUTENCAO : "é responsável"
    MANUTENCAO ||--o{ ITEM_MANUTENCAO : "contém"
    PECA |o--o{ ITEM_MANUTENCAO : "é usada em"
    MANUTENCAO ||--o{ NOTIFICACAO : "gera"

    USUARIO {
        BIGINT id PK
        VARCHAR nome
        VARCHAR email UK
        VARCHAR senha "hash BCrypt"
        BOOLEAN ativo
        VARCHAR perfil "GESTOR, OPERADOR ou MECANICO"
    }
    OPERADOR {
        BIGINT usuario_id PK, FK
        VARCHAR matricula UK
    }
    MECANICO {
        BIGINT usuario_id PK, FK
        VARCHAR especialidade
        VARCHAR registro_profissional UK
    }
    EQUIPAMENTO_AGRICOLA {
        BIGINT id PK
        VARCHAR patrimonio UK
        VARCHAR tipo
        VARCHAR marca
        VARCHAR modelo
        INT ano
        DECIMAL horimetro "somado pelos registros de horas"
        ENUM status "ATIVO, EM_MANUTENCAO, INATIVO"
    }
    REGISTRO_HORAS_OPERACAO {
        BIGINT id PK
        BIGINT equipamento_id FK
        BIGINT operador_id FK
        DATE data
        DECIMAL horas
        VARCHAR observacao
        VARCHAR id_cliente UK "UUID do app (offline)"
    }
    MANUTENCAO {
        BIGINT id PK
        BIGINT equipamento_id FK
        BIGINT solicitante_id FK "qualquer usuário"
        BIGINT mecanico_id FK "opcional na abertura"
        ENUM tipo "PREVENTIVA, CORRETIVA"
        TEXT descricao
        DATETIME data_abertura "automática"
        DATE data_prevista
        DATETIME data_conclusao "automática"
        ENUM status "ABERTA, EM_ANDAMENTO, CONCLUIDA, CANCELADA"
        ENUM prioridade "BAIXA, MEDIA, ALTA, URGENTE"
        DECIMAL custo_total "soma dos itens"
        VARCHAR id_cliente UK "UUID do app (offline)"
    }
    ITEM_MANUTENCAO {
        BIGINT id PK
        BIGINT manutencao_id FK
        BIGINT peca_id FK "só para PECA"
        ENUM tipo_item "PECA, SERVICO"
        VARCHAR descricao
        DECIMAL quantidade
        DECIMAL valor_unitario
    }
    PECA {
        BIGINT id PK
        VARCHAR codigo UK
        VARCHAR nome
        VARCHAR fabricante
        VARCHAR unidade
        DECIMAL estoque_minimo
        DECIMAL quantidade_estoque
        VARCHAR localizacao
        DATETIME ultima_atualizacao_estoque
    }
    NOTIFICACAO {
        BIGINT id PK
        BIGINT usuario_id FK
        BIGINT manutencao_id FK
        ENUM tipo "MANUTENCAO_ATRIBUIDA, _CONCLUIDA, _CANCELADA"
        VARCHAR mensagem
        DATETIME data_envio
        BOOLEAN lida
    }
```

### Mudanças em relação ao diagrama original (13 → 9 tabelas)

| Diagrama original | Modelo implementado | Motivo |
|---|---|---|
| `RELATORIO_MANUTENCAO` e `RELATORIO_MANUTENCAO_ITEM` | Removidas; relatório calculado em `GET /relatorios/manutencoes` | O relatório é dado derivado das manutenções; calculado na hora, está sempre atualizado |
| `ESTOQUE` (1 peça → N locais) | Colunas `quantidade_estoque`, `localizacao` e `ultima_atualizacao_estoque` em `PECA` | Permite baixar o estoque ao usar a peça sem ambiguidade de local |
| `GESTOR_ADMINISTRADOR` (só a chave) | Coluna `perfil` em `USUARIO` | A tabela não tinha atributos próprios |
| `MANUTENCAO.solicitante_id` → `OPERADOR` | → `USUARIO` | Gestores também abrem manutenções (ex.: preventivas) |
| `ITEM_MANUTENCAO.tipo_item` sem domínio definido | `PECA` ou `SERVICO`; `peca_id` opcional; nova coluna `descricao` | A mão de obra também entra no custo total |
| `status`, `tipo`, `prioridade` em VARCHAR livre | ENUM com valores fixos | Evita valores inconsistentes como "concluida" / "Concluída" |
| Datas automáticas como DATE | DATETIME | Registram também a hora do evento |
| — | Coluna `id_cliente` (opcional, única) em `REGISTRO_HORAS_OPERACAO` e `MANUTENCAO` | O app offline reenvia lançamentos com o mesmo id sem duplicar |

## Endpoints

Todos os caminhos abaixo ficam sob o prefixo **`/api`** (ex.: `GET /api/equipamentos`). A raiz `/`
é do app web.

| Recurso | Método e caminho | Descrição |
|---|---|---|
| Autenticação | `POST /auth/login` | Confere e-mail e senha e devolve o usuário (401 se inválido ou inativo) |
| Equipamentos | `GET /equipamentos?status=` | Lista (filtro opcional por status) |
| | `GET /equipamentos/{id}` | Busca por id |
| | `POST /equipamentos` | Cadastra |
| | `PUT /equipamentos/{id}` | Atualiza dados cadastrais |
| | `PATCH /equipamentos/{id}/status` | Ativa ou inativa |
| | `DELETE /equipamentos/{id}` | Exclui (se não tiver histórico) |
| Peças | `GET /pecas` · `GET /pecas/{id}` · `POST /pecas` · `PUT /pecas/{id}` · `DELETE /pecas/{id}` | CRUD de peças e estoque |
| | `GET /pecas/estoque-baixo` | Peças no estoque mínimo ou abaixo dele |
| Gestores | `GET` · `GET /{id}` · `POST` · `PUT /{id}` · `DELETE /{id}` em `/gestores` | CRUD (na edição, senha vazia mantém a atual) |
| Operadores | idem em `/operadores` | CRUD |
| Mecânicos | idem em `/mecanicos` | CRUD |
| Usuários | `GET /usuarios?perfil=` · `GET /usuarios/{id}` | Consulta geral de todos os perfis |
| Registros de horas | `GET /registros-horas?equipamentoId=&operadorId=` · `GET /{id}` · `POST` · `PUT /{id}` · `DELETE /{id}` | CRUD (atualiza o horímetro; `idCliente` opcional no POST) |
| Manutenções | `GET /manutencoes?status=&equipamentoId=&mecanicoId=` | Lista com filtros |
| | `GET /manutencoes/{id}` | Busca com os itens |
| | `POST /manutencoes` | Abre uma manutenção (`idCliente` opcional) |
| | `PUT /manutencoes/{id}` | Edita uma manutenção em aberto |
| | `PATCH /manutencoes/{id}/status` | Muda o status |
| | `DELETE /manutencoes/{id}` | Exclui (só ABERTA ou CANCELADA) |
| Itens da manutenção | `GET` · `GET /{itemId}` · `POST` · `PUT /{itemId}` · `DELETE /{itemId}` em `/manutencoes/{id}/itens` | Peças e serviços |
| Notificações | `GET /notificacoes?usuarioId=&lida=` · `GET /{id}` · `PATCH /{id}/lida` · `DELETE /{id}` | Consulta e leitura |
| Relatórios | `GET /relatorios/manutencoes?inicio=aaaa-mm-dd&fim=aaaa-mm-dd` | Totais do período |

### Formato dos erros

Todos os erros seguem o mesmo JSON:

```json
{
  "timestamp": "2026-11-26T10:15:30",
  "status": 409,
  "erro": "Conflict",
  "mensagem": "Estoque insuficiente da peça FLT-OL-001: disponível 2 UN, solicitado 5 UN",
  "caminho": "/api/manutencoes/1/itens",
  "campos": []
}
```

- **400**: dados inválidos (a lista `campos` mostra cada campo com problema)
- **401**: login recusado (e-mail ou senha inválidos, ou usuário desativado)
- **404**: registro não encontrado
- **409**: regra de negócio violada (duplicidade, estoque insuficiente, status inválido, exclusão com vínculos)

## Regras de negócio

**Manutenções**
- Fluxo de status: `ABERTA → EM_ANDAMENTO → CONCLUIDA`, ou `ABERTA/EM_ANDAMENTO → CANCELADA`.
- Ao abrir: status ABERTA, data de abertura e custo zero são definidos pelo sistema. O equipamento passa para `EM_MANUTENCAO`.
- Mecânico é opcional na abertura e obrigatório para iniciar (`EM_ANDAMENTO`). No app, um mecânico
  pode **assumir** uma manutenção que ainda não tem responsável (o app faz o `PUT` com o id dele).
- Concluir registra a data de conclusão. Concluir ou cancelar devolve o equipamento para `ATIVO` se ele não tiver outra manutenção em aberto.
- Manutenções concluídas ou canceladas não podem ser editadas.
- Só é possível excluir manutenções ABERTAS ou CANCELADAS.
- Equipamento inativo não recebe manutenção.

**Itens e estoque**
- Item do tipo `PECA` baixa a quantidade do estoque (erro 409 se não houver saldo).
- Editar ou remover o item, ou cancelar a manutenção, devolve as peças ao estoque.
- O custo total da manutenção é recalculado a cada mudança nos itens.

**Horas de operação**
- Cada registro soma as horas ao horímetro do equipamento; corrigir ou excluir o registro ajusta o horímetro.

**Lançamentos feitos sem internet**
- `POST /registros-horas` e `POST /manutencoes` aceitam um `idCliente` (UUID). Se já existir um registro
  com o mesmo `idCliente`, a API devolve esse registro em vez de criar outro: reenviar é seguro.

**Notificações** (geradas automaticamente)
- O mecânico é avisado quando é designado para uma manutenção.
- O solicitante é avisado quando a manutenção é concluída ou cancelada.

**Cadastros**
- Patrimônio, código da peça, e-mail, matrícula e registro profissional são únicos.
- Equipamentos, peças e usuários com histórico não podem ser excluídos: equipamentos e usuários devem ser inativados.
- Senhas são gravadas com hash BCrypt e nunca aparecem nas respostas. A senha é obrigatória no cadastro;
  na edição, enviar a senha vazia (ou omitir) mantém a atual.
- Usuários desativados não conseguem entrar no app.

## Estrutura do projeto

```
src/main/java/com/manutencao
├── ManutencaoMaquinasApplication.java   ponto de entrada
├── config/        Swagger, BCrypt, prefixo /api e carga de dados de exemplo
├── controller/    endpoints REST (com anotações do Swagger)
├── dto/           objetos de entrada (com validação) e de saída da API
├── exception/     exceções e tratamento global de erros
├── frontend/      encaminha as telas do app (ex.: /manutencoes/3) para o index.html
├── model/         entidades JPA (tabelas) e enums
├── repository/    interfaces Spring Data JPA (acesso ao banco)
└── service/       regras de negócio
src/main/resources/static/   app web já compilado (gerado por `npm run build`)
src/test/java/...            testes unitários e de integração da API

app/                         código-fonte do app web (React + Vite + PWA)
├── public/        ícones do app (gerados de icone.svg com `npm run icones`)
└── src/
    ├── api/         cliente HTTP e funções de cada endpoint
    ├── components/  layout, menu por perfil, campos, listas, selos de status
    ├── context/     usuário logado e avisos rápidos
    ├── offline/     fila de lançamentos sem internet (IndexedDB)
    ├── pages/       telas
    └── util/        formatação (datas, moeda, rótulos)
```
