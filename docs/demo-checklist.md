# Checklist de Demo — HealthFlow Municipal

## ✅ Antes da Reunião

### Preparação Técnica (15 min antes)
- [ ] Subir a stack: `docker compose up --build`
- [ ] Aguardar ~60 segundos para todos os serviços iniciarem
- [ ] Verificar containers: `docker compose ps` (todos devem estar "Up")

### Verificação do Sistema
- [ ] Aceder a http://localhost:5173
- [ ] Fazer login como `manager1` / `manager1`
- [ ] Confirmar que o Dashboard mostra:
  - [ ] Total Open >= 8
  - [ ] Total Breached >= 1
  - [ ] Total Critical >= 2
- [ ] Confirmar que "Out of SLA Requests" tem pelo menos 1 caso

### Teste de Exportação
- [ ] Clicar em "Download Dashboard PDF" — verificar se o PDF abre corretamente
- [ ] Clicar em "Download Out-of-SLA CSV" — verificar se o ficheiro é gerado

### Preparação do Ambiente
- [ ] Fechar outras janelas/aplicações desnecessárias
- [ ] Preparar browser em modo apresentação (F11 para fullscreen)
- [ ] Ter o README.md aberto numa tab para referência

---

## 🎬 Durante a Reunião

### Roteiro (5 minutos)

#### 1. Introdução (30s)
- [ ] Explicar o objetivo: "Sistema para gestão de pedidos de saúde com controlo de SLA e auditoria"
- [ ] Mencionar o problema: "Risco jurídico por falta de rastreabilidade"

#### 2. Login e Dashboard (1 min)
- [ ] Mostrar login com `manager1`
- [ ] Explicar cada KPI:
  - Total Open — pedidos em aberto
  - Total Critical — casos urgentes
  - Total Breached — SLA ultrapassado
  - Breach Rate — taxa de incumprimento

#### 3. Caso Fora de SLA (1.5 min)
- [ ] Clicar no caso breached na tabela "Out of SLA"
- [ ] Mostrar informação do pedido (tipo, prioridade, datas)
- [ ] Mostrar informação do cidadão
- [ ] **DESTACAR a Timeline de Auditoria**:
  - REQUEST_CREATED — "quem criou e quando"
  - SLA_DEFINED — "prazo definido automaticamente"
  - SLA_BREACHED — "sistema registou o incumprimento"
- [ ] Enfatizar: "Isto é a proteção jurídica — tudo está registado"

#### 4. Exportação (1 min)
- [ ] Voltar ao Dashboard
- [ ] Baixar Dashboard PDF — "relatório para a direção"
- [ ] Baixar Out-of-SLA CSV — "para análise detalhada"

#### 5. Completar um Caso (1 min)
- [ ] Abrir um caso da lista "Recent Requests"
- [ ] Clicar em "Mark Completed"
- [ ] Mostrar o evento REQUEST_COMPLETED na timeline
- [ ] Voltar ao Dashboard — mostrar números atualizados

---

## 📤 Depois da Reunião

### Entregáveis
- [ ] Enviar o PDF do Dashboard gerado durante a demo
- [ ] Enviar link para o repositório (se aplicável)
- [ ] Enviar este documento como referência

### Follow-up
- [ ] Agendar próxima reunião para discussão de requisitos específicos
- [ ] Listar questões/dúvidas levantadas durante a demo
- [ ] Documentar feedback recebido

### Próximos Passos do Piloto
- [ ] Definir município piloto (se ainda não definido)
- [ ] Identificar utilizadores para teste
- [ ] Definir SLAs específicos por tipo de pedido
- [ ] Planear integração com sistemas existentes
- [ ] Definir cronograma de formação

---

## 🔧 Comandos Úteis

### Resetar dados de demo (antes de nova apresentação)
```powershell
$resp = Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8081/realms/healthflow-municipal/protocol/openid-connect/token" `
  -ContentType "application/x-www-form-urlencoded" `
  -Body "client_id=healthflow-api&grant_type=password&username=manager1&password=manager1"
$TOKEN = $resp.access_token

Invoke-WebRequest -Method Post `
  -Uri "http://localhost:8080/api/admin/demo/reset" `
  -Headers @{ Authorization = "Bearer $TOKEN" }
```

### Verificar logs do backend
```bash
docker logs healthflow-backend --tail 50
```

### Parar tudo
```bash
docker compose down
```

### Parar e limpar volumes (reset completo)
```bash
docker compose down -v
```

---

## 📞 Contactos de Suporte

- **Técnico**: [inserir contacto]
- **Produto**: [inserir contacto]
- **Município de Leiria**: saude@cm-leiria.pt
