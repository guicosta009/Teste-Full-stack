# Industrial Production Optimizer

Aplicação full-stack para otimização de produção industrial: dados o estoque atual de matérias-primas e as receitas (composições) dos produtos, o sistema sugere o que produzir e em que quantidade para maximizar o lucro estimado (receita).

---

## Sobre o Projeto

O backend expõe REST para ingredientes, produtos (com composições) e um endpoint de otimização. O frontend consome a API, permite CRUD de matérias-primas e produtos, e chama o otimizador na tela de Planejamento. A lógica de maximização de lucro com restrição de estoque está no **ProductionService** e usa um **algoritmo guloso (Greedy)**.

---

## Lógica de Otimização

Problema: maximizar a receita dado um estoque finito de ingredientes e produtos com preço e receita conhecidos.

Solução implementada (heurística gulosa):

1. **Ordenação:** produtos ordenados por preço de venda **decrescente**.
2. **Estoque temporário:** cópia em memória do estoque atual (simulação; o banco não é alterado).
3. **Para cada produto nessa ordem:** calcula-se a quantidade máxima fabricável com o estoque temporário (mínimo de `floor(disponível / necessário por unidade)` sobre todos os ingredientes da receita). Se for > 0, adiciona essa produção à sugestão e **deduz** as quantidades usadas do estoque temporário.
4. **Resultado:** lista de itens sugeridos e lucro total estimado (soma dos subtotais).

Por que guloso por preço: uma única passagem, sem busca combinatória; em cenários em que o gargalo é o mesmo pool de matérias-primas, priorizar maior preço tende a aumentar o lucro. O teste `ProductionServiceGreedyTest` garante que, com um único ingrediente escasso compartilhado por dois produtos, só o de **maior preço** é sugerido.

---

## Tecnologias

| Camada   | Stack |
|----------|--------|
| Backend  | Spring Boot 3, Java 17, Maven, JPA/Hibernate, H2 (arquivo) |
| Frontend | Vue 3, Vite, Vue Router, Axios, Tailwind CSS, vue-i18n |

---

## Diferenciais Técnicos

- **i18n:** Interface em Português (BR) e Inglês (US) via vue-i18n; toggle na barra lateral. Tradução de labels, botões, mensagens e Dashboard.
- **Testes:** Backend com JUnit 5 e Spring Boot Test (incl. teste do guloso); frontend com Vitest e Vue Test Utils em `frontend/tests/unit/`.

---

## Como Rodar

### Backend

**Quickstart (recommended)** — use the `dev` profile so schema and data are seeded automatically. From `backend/` (so the DB file is under `backend/data/`):

```bash
cd backend
set SPRING_PROFILES_ACTIVE=dev
.\mvnw.cmd spring-boot:run -Dapp.db.path=./data/factorydb
```

In H2 Console use JDBC URL: `jdbc:h2:file:./data/factorydb`.

Linux/macOS:

```bash
cd backend
export SPRING_PROFILES_ACTIVE=dev
./mvnw spring-boot:run -Dapp.db.path=./data/factorydb
```

- **API:** http://localhost:8080  
- **H2 Console:** http://localhost:8080/h2-console  
  - **JDBC URL (as in logs when run from repo root):** `jdbc:h2:file:./backend/data/factorydb`  
  - **User:** `sa` **Password:** *(leave empty)*  

The database is seeded from `schema.sql` and `data.sql` (UTF-8); use the `dev` profile so these scripts run on startup.

**`app.db.path`** — Config property for the H2 file path (relative to working directory). Default: `./backend/data/factorydb` (run from repo root). To run from `backend/` with DB under `backend/data/`:  
`.\mvnw.cmd spring-boot:run -Dapp.db.path=./data/factorydb` (and use JDBC URL `jdbc:h2:file:./data/factorydb` in H2 Console).

**Common issue:** Do **not** use `jdbc:h2:~/test`; it points to the user home and the DB may not exist. Use the same path as `app.db.path` (e.g. `jdbc:h2:file:./backend/data/factorydb`).

**Reset DB:** Delete `backend/data/factorydb.mv.db` (and `factorydb.trace.db` if present), then restart the backend with the `dev` profile so `schema.sql` and `data.sql` are re-applied.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

- App: **http://localhost:5173**

Use a tela **Planejamento** para chamar o otimizador e ver a sugestão e o lucro total estimado. O idioma pode ser trocado pelo toggle na lateral.

---

## Screenshots

Os prints da aplicação ficam na pasta **assets/** e são referenciados no README:

| Arquivo | Descrição |
|--------|-----------|
| `assets/dashboard.png` | Dashboard com cards de resumo de estoque |
| `assets/products-crud.png` | CRUD de produtos (lista e/ou formulário) |
| `assets/planning-result.png` | Tela de Planejamento com resultado da otimização (sugestões + lucro total) |

Coloque os três arquivos em `assets/` para que os links abaixo funcionem:

![Dashboard](assets/dashboard.png)  
![Produtos CRUD](assets/products-crud.png)  
![Planejamento – resultado](assets/planning-result.png)

---

## Testes

### Backend

```bash
cd backend
.\mvnw.cmd test
```

No Linux/macOS: `./mvnw test`. Os testes usam **H2 em memória** (perfil `test`) e são **transacionais** (`@Transactional`); cada teste roda em ambiente limpo.

**O que é validado:**

- Priorização por maior valor: com ingrediente escasso compartilhado por dois produtos, apenas o de maior preço entra na sugestão (`ProductionServiceGreedyTest`).
- Consistência de estoque: a simulação não consome mais matéria-prima do que a disponível.
- Precisão decimal com `BigDecimal` para evitar erros de arredondamento.
- Estoque insuficiente: quando não há insumos para nenhum produto, a lista de sugestões fica vazia e o lucro total é zero.

### Frontend

```bash
cd frontend
npm run test:unit
```

Para execução única (CI): `npm run test:unit -- --run`. Testes em `frontend/tests/unit/` (Vitest + Vue Test Utils): componente `LoadingSpinner` e mock da função de tradução `$t` (i18n).

---

## Estrutura do Projeto

- **backend/** — Lógica Java: `controller` (REST: ingredients, products, production/optimize), `service` (`ProductionService` = otimizador guloso), `model`, `repository`, `dto`, `exception`, `config` (CORS). Dados iniciais em `schema.sql` e `data.sql`.
- **frontend/** — Vue 3: Dashboard, Matéria-Prima e Produtos (CRUD), Planejamento (chamada a `/api/production/optimize`). Traduções em `src/locales` (pt.json, en.json). **Testes unitários em `frontend/tests/unit/`** (Vitest; config no `vite.config.js`).
- **assets/** — Screenshots da aplicação (dashboard, produtos, planejamento) referenciados no README.

---

*Uso interno / demonstração.*
