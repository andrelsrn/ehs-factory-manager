# Orbis — EHS/SST Factory Manager (Backend API)

> **Cuidado 360°: Saúde, Segurança do Trabalho e RH**  
> API REST em **Java 21 + Spring Boot** para gestão integrada de colaboradores, controle de EPIs (NR-06), acidentes e análise holística, Kaizens de segurança/ergonomia, saúde ocupacional com prontuário digital multidisciplinar e dashboard analítico industrial.

---

## Principais Funcionalidades

### RH & Estrutura Fabril (`com.fabrica.ehs.rh`)
- Gestão de **setores fabris** com grau de risco (NR-04).
- Cadastro e edição de **colaboradores** com geração automática de matrícula via sequence do PostgreSQL (`seq_employee_matricula`).
- Suporte a **candidatos em pré-admissão (`PRE_ADMISSION`)** sem matrícula até a aprovação no ASO Admissional.

### Segurança — Controle de EPIs / NR-06 (`com.fabrica.ehs.seguranca.epi`)
- Catálogo de EPIs com **Certificado de Aprovação (CA)**, data de validade, vida útil em dias e controle de estoque.
- **Bloqueio automático** de entregas quando o CA está vencido ou o colaborador está desligado.
- Registro de entregas com **hash SHA-256** de assinatura digital, baixa automática de estoque e cálculo da data prevista de troca.
- Alerta de EPIs com vencimento próximo (`/entregas-epi/vencendo`).

### Segurança — Acidentes & Análise Holística (`com.fabrica.ehs.seguranca.acidente`)
- Registro de acidentes típicos, de trajeto e quase-acidentes (`NEAR_MISS`), vinculados ao setor da ocorrência e à **Tabela 13 do eSocial** (partes do corpo).
- Cálculo automático do **tempo de casa até o acidente** (`diasCasaNoAcidente`).
- Controle de **CAT**, gravidade (`WITHOUT_LEAVE`, `WITH_LEAVE`, `FATAL`) e **Análise Holística** (5 Porquês, Ishikawa e causa raiz) em `JSONB`.

### Segurança — Kaizens & Ergonomia (`com.fabrica.ehs.seguranca.kaizen`)
- Submissão e avaliação de melhorias contínuas por setor e categoria (`ERGONOMICS`, `MACHINE_GUARDING`, `CHEMICAL`, `LAYOUT`).
- Acompanhamento de **redução de risco ergonômico** (pontuação REBA/RULA antes e depois) e evidências visuais (antes/depois).

### Saúde Ocupacional & Prontuário Digital (`com.fabrica.ehs.saude`)
- Cadastro de equipe multidisciplinar (**CRM**, **COREN**, **CRFa**, **CRP**) com suporte a Medicina do Trabalho, Ortopedia, Fonoaudiologia, Psicologia e Enfermagem.
- Agendamento e conclusão de consultas/ASOs:
  - Aprovação no `ASO_ADMISSION` (`FIT` / `FIT_WITH_RESTRICTIONS`) **ativa o colaborador e gera a matrícula automaticamente**.
  - Reprovação (`UNFIT`) mantém o candidato como `UNFIT_ADMISSION` **sem matrícula**.
- Controle de afastamentos com **encaminhamento automático ao INSS** (`totalDias > 15`) e **proteção de sigilo LGPD** (mascaramento do CID-10 fora da visão médica).
- **Prontuário Digital** (`medical_records` e `medical_record_entries`, modelo *append-only*) com fichas estruturadas em `JSONB` por especialidade e anotações confidenciais protegidas.

### Dashboard Analítico (`com.fabrica.ehs.analytics`)
- KPIs gerais de RH, segurança, EPIs, Kaizens e saúde com filtro por período.
- **Dias sem acidentes com afastamento** e contador de **atendimentos de hoje**.
- **Comparativo com o período anterior**, **tendência mensal** (acidentes, quase-acidentes e dias perdidos) e **razão quase-acidente ÷ acidente**.
- Distribuições por **setor**, **parte do corpo**, **tempo de casa**, **dia da semana** e **turno**, além do total de **pontos de risco ergonômico reduzidos**.

---

## Arquitetura & Stack

O projeto adota um **Monólito Modular** com **Spring Modulith**, separando domínios por pacotes de negócio e mantendo o esquema versionado com **Flyway**.

| Camada | Tecnologia |
| :--- | :--- |
| Linguagem | Java 21 |
| Framework | Spring Boot |
| Modularização | Spring Modulith |
| Banco de Dados | PostgreSQL (com suporte a `JSONB` e `BYTEA`) |
| Migrations | Flyway |
| Persistência | Spring Data JPA / Hibernate |
| Validação | Jakarta Bean Validation |
| Produtividade | Lombok |

```text
src/main/java/com/fabrica/ehs
├── comum/                   # EntidadeAuditavel, exceções de negócio e configs
├── rh/                      # Setores fabris e colaboradores
├── seguranca/
│   ├── epi/                 # Catálogo NR-06 e entregas com hash SHA-256
│   ├── acidente/            # Ocorrências, partes do corpo e análise holística
│   └── kaizen/              # Kaizens de segurança e ergonomia
├── saude/                   # Equipe médica, ASOs, afastamentos e prontuário digital
└── analytics/               # Queries nativas otimizadas e indicadores gerenciais
```

---

## Principais Endpoints da API

Base URL local: `http://localhost:8080/api/v1`

### RH
| Método | Endpoint | Descrição |
| :--- | :--- | :--- |
| `GET` | `/setores` | Lista setores fabris ativos |
| `GET` | `/colaboradores` | Lista colaboradores (paginado) |
| `POST` | `/colaboradores` | Cadastra colaborador |
| `PUT` | `/colaboradores/{id}` | Atualiza dados do colaborador |

### EPIs (NR-06)
| Método | Endpoint | Descrição |
| :--- | :--- | :--- |
| `GET` | `/epis` | Lista catálogo de EPIs |
| `POST` | `/epis` | Cadastra novo EPI com CA e validade |
| `POST` | `/entregas-epi` | Registra entrega com validação de CA e hash SHA-256 |
| `GET` | `/entregas-epi/vencendo?dias=15` | Lista entregas próximas da troca |

### Acidentes & Kaizens
| Método | Endpoint | Descrição |
| :--- | :--- | :--- |
| `GET` | `/acidentes` | Lista ocorrências registradas |
| `POST` | `/acidentes` | Registra acidente ou quase-acidente |
| `GET` | `/partes-corpo` | Lista partes do corpo (Tabela 13 eSocial) |
| `GET` | `/kaizens` | Lista Kaizens de segurança e ergonomia |
| `POST` | `/kaizens` | Cadastra novo Kaizen |
| `PATCH` | `/kaizens/{id}/avaliar` | Avalia status e pontuação ergonômica final |

### Saúde Ocupacional & Prontuário Digital
| Método | Endpoint | Descrição |
| :--- | :--- | :--- |
| `GET` / `POST` | `/saude/equipe-medica` | Lista / cadastra profissionais (CRM, COREN, CRFa, CRP) |
| `GET` / `POST` | `/saude/consultas` | Lista / agenda consultas e ASOs |
| `PATCH` | `/saude/consultas/{id}/concluir` | Conclui consulta e efetiva/barra matrícula em ASO Admissional |
| `GET` / `POST` | `/saude/afastamentos` | Lista (com `?visaoMedica=true\|false` para LGPD) / registra afastamento |
| `POST` | `/saude/candidatos` | Cadastra candidato em pré-admissão sem matrícula |
| `GET` / `PUT` | `/saude/prontuarios/{colaboradorId}` | Consulta / atualiza cabeçalho do prontuário (`?especialidade=` e `?exibirSigilo=`) |
| `POST` | `/saude/prontuarios/{colaboradorId}/entradas` | Adiciona ficha de Medicina, Fonoaudiologia ou Psicologia |

### Dashboard Analítico
| Método | Endpoint | Descrição |
| :--- | :--- | :--- |
| `GET` | `/dashboard?dataInicio=YYYY-MM-DD&dataFim=YYYY-MM-DD` | Retorna KPIs, comparativos, tendências e distribuições |

---

## Como Executar Localmente

### Pré-requisitos
- **Java 21**
- **Maven** (ou `./mvnw` incluído no projeto)
- **PostgreSQL** (local ou via Docker)

### Passos
1. Clone o repositório:
   ```bash
   git clone https://github.com/andrelsrn/ehs-factory-manager.git
   cd ehs-factory-manager
   ```

2. Configure as credenciais do PostgreSQL em `src/main/resources/application.yml` (ou via variáveis de ambiente).

3. Inicie a aplicação (as migrations do **Flyway** são executadas automaticamente na subida):
   ```bash
   ./mvnw spring-boot:run
   ```

4. A API estará disponível em `http://localhost:8080`.

---

## Segurança e Conformidade (LGPD)

- **Sigilo de CID-10:** afastamentos ocultam o código CID-10 (`RESTRITO_LGPD`) quando consultados fora da visão médica.
- **Prontuário Digital:** registros são *append-only* (sem sobrescrita de histórico) e anotações confidenciais de psicologia/medicina são mascaradas quando `exibirSigilo=false`.
- **Próximos passos de produção:** substituir codificação Base64 das notas clínicas por criptografia AES-256 via KMS, adicionar autenticação/autorização (Spring Security + JWT) por perfil e implementar cálculo real de HHT/TF/TG (ABNT NBR 14280).

---

## Front-end

Este backend é consumido pelo **Orbis Web** (`ehs-factory-web`), construído em **React + TypeScript + Vite + Tailwind + Recharts**.

---

## Autor

Desenvolvido por **André** — Projeto **Orbis EHS/SST**.