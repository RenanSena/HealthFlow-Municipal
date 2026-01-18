# HealthFlow Municipal

Sistema de gestão de pedidos de saúde municipal com controlo de SLA e auditoria completa.

> **Nota**: Conversamos em português, mas todas as nomenclaturas e código estão em inglês.

---

## 🚀 O que é o HealthFlow Municipal

O HealthFlow Municipal é uma plataforma para gestão de pedidos de saúde em municípios portugueses, com foco em:

- **Controlo de SLA** — cada tipo de pedido tem prazo definido; o sistema alerta quando há risco de incumprimento
- **Auditoria completa** — registo de quem fez o quê e quando, para proteção jurídica
- **Dashboard em tempo real** — visão geral de casos abertos, críticos e fora de SLA
- **Exportação** — relatórios em PDF e CSV para prestação de contas

---

## 📦 Como subir tudo (1 comando)

```bash
docker compose up --build
```

Aguarde ~60 segundos para todos os serviços iniciarem. O sistema já vem com **dados de demo** pré-carregados.

---

## 🔗 URLs

| Serviço | URL | Descrição |
|---------|-----|-----------|
| **Frontend** | http://localhost:5173 | Aplicação web principal |
| **Backend Health** | http://localhost:8080/actuator/health | Health check do backend |
| **Keycloak Admin** | http://localhost:8081 | Consola de administração (admin/admin) |

---

## 🔐 Credenciais de Demo

Realm Keycloak: `healthflow-municipal`

| Utilizador | Password | Role | Permissões |
|------------|----------|------|------------|
| `manager1` | `manager1` | CASE_MANAGER | Criar, ver, completar pedidos, exportar, resetar demo |
| `auditor1` | `auditor1` | AUDITOR | Ver pedidos, exportar relatórios |
| `agent1` | `agent1` | CASE_AGENT | Criar e ver pedidos |
| `admin1` | `admin1` | ADMIN | Administração do sistema |

---

## 🎬 Roteiro de Demo (5 minutos)

**Objetivo**: Demonstrar como o sistema reduz risco jurídico através de controlo de SLA e auditoria.

### Passo 1 — Login (30s)
1. Aceder a http://localhost:5173
2. Fazer login como `manager1` / `manager1`

### Passo 2 — Dashboard (1 min)
Mostrar os KPIs principais:
- **Total Open** — pedidos em aberto
- **Total Critical** — pedidos críticos ou em risco
- **Total Breached** — pedidos que ultrapassaram o SLA
- **Breach Rate** — taxa de incumprimento

### Passo 3 — Caso Fora de SLA (1.5 min)
1. Na secção "Out of SLA Requests", clicar no ID do caso breached
2. Na página de detalhes, mostrar:
   - **Informação do pedido** — tipo, prioridade, status, SLA
   - **Informação do cidadão** — dados de contacto
   - **Timeline de auditoria** — eventos ordenados cronologicamente:
     - `REQUEST_CREATED` — quando foi criado e por quem
     - `SLA_DEFINED` — prazo definido automaticamente
     - `SLA_BREACHED` — sistema registou o incumprimento

### Passo 4 — Exportação (1 min)
1. Voltar ao Dashboard
2. Clicar em **"Download Dashboard PDF"** — relatório completo
3. Clicar em **"Download Out-of-SLA CSV"** — lista para análise

### Passo 5 — Completar um Caso (1 min)
1. Abrir um caso qualquer da lista "Recent Requests"
2. Clicar em **"Mark Completed"**
3. Ver o evento `REQUEST_COMPLETED` aparecer na timeline
4. Voltar ao Dashboard e ver os números atualizados

---

## 🔄 Como Resetar os Dados de Demo

Para voltar ao estado inicial da demo (útil antes de apresentações):

### PowerShell
```powershell
# Obter token
$resp = Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8081/realms/healthflow-municipal/protocol/openid-connect/token" `
  -ContentType "application/x-www-form-urlencoded" `
  -Body "client_id=healthflow-api&grant_type=password&username=manager1&password=manager1"
$TOKEN = $resp.access_token

# Resetar dados
Invoke-WebRequest -Method Post `
  -Uri "http://localhost:8080/api/admin/demo/reset" `
  -Headers @{ Authorization = "Bearer $TOKEN" }
```

### Bash/cURL
```bash
TOKEN=$(curl -s -X POST \
  "http://localhost:8081/realms/healthflow-municipal/protocol/openid-connect/token" \
  -d "client_id=healthflow-api&grant_type=password&username=manager1&password=manager1" \
  | jq -r .access_token)

curl -X POST "http://localhost:8080/api/admin/demo/reset" \
  -H "Authorization: Bearer $TOKEN"
```

---

## ⚙️ Configuração do Município (Modo Piloto)

O sistema está configurado para o **Município de Leiria** como piloto. Esta configuração está em:

```
request-service/src/main/resources/application-pilot.yaml
```

```yaml
municipality:
  name: "Municipio de Leiria"
  legalDisclaimer: "Sistema de apoio à decisão. Não substitui avaliação clínica do SNS."
  supportEmail: "saude@cm-leiria.pt"

pilot:
  seed-demo-data: true
```

O frontend consome estes dados via endpoint público:
```
GET /api/public/municipality
```

Para personalizar para outro município, basta alterar o ficheiro YAML e reiniciar o backend.

---

## 🛠️ Troubleshooting

### O frontend não carrega
- Verificar se todos os containers estão a correr: `docker compose ps`
- Aguardar ~60s após o `docker compose up` para o Keycloak iniciar

### Erro 401 Unauthorized
- O token pode ter expirado (validade: 5 minutos)
- Fazer logout e login novamente

### Dashboard mostra zeros
- Verificar se o seed de demo correu: `docker logs healthflow-backend | grep "Demo Data Seed"`
- Se necessário, resetar os dados com o endpoint `/api/admin/demo/reset`

### Keycloak não responde
- Aguardar mais tempo (pode demorar até 2 minutos na primeira vez)
- Verificar logs: `docker logs healthflow-keycloak`

---

## 📁 Estrutura do Projeto

```
healthflow-municipal-starter/
├── request-service/          # Backend Spring Boot
│   ├── src/main/java/        # Código fonte
│   └── src/main/resources/   # Configurações e migrations
├── healthflow-web/           # Frontend React + Vite
├── infra/                    # Configuração Keycloak
├── scripts/                  # Scripts de utilidade
├── docs/                     # Documentação adicional
└── docker-compose.yml        # Orquestração de containers
```

---

## 📋 Próximos Passos do Piloto

1. Validar fluxo completo com utilizadores reais
2. Ajustar SLAs por tipo de pedido conforme regulamento municipal
3. Integrar com sistemas existentes (SNS, IPSS)
4. Formação de utilizadores
5. Go-live em ambiente de produção
