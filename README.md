# SmartCity — Sistema Inteligente de Gestão Municipal

Aplicação Java (JavaFX) com os módulos do plano técnico original, mais Portal do
Cidadão, Portal Público e novas funções de Smart City operacional. É um **projecto Maven** — o mesmo formato de projecto abre
sem qualquer configuração manual tanto no **NetBeans** como no **VS Code**.

---

## 1. Pré-requisitos

- **JDK 25 LTS ou superior** instalado (`java -version` no terminal para confirmar)
- **Ligação à internet na primeira vez** que abrires o projecto — o Maven descarrega
  sozinho as bibliotecas do JavaFX; não precisas de instalar nenhum SDK à parte.
- O NetBeans já traz o Maven embutido. Para o VS Code ou terminal, confirma `mvn -version`
  (se não tiveres, https://maven.apache.org/download.cgi).

---

## 2. Como abrir no NetBeans (o que vais usar na aula)

1. Ficheiro → **Abrir Projecto...**
2. Selecciona a pasta `smartcity-java` (a que tem o `pom.xml` dentro — não entres nela)
3. O NetBeans reconhece automaticamente como projecto Maven
4. Na primeira vez, espera o NetBeans descarregar as dependências (barra de progresso
   em baixo) — precisa de internet nessa primeira vez
5. Botão direito no projecto → **Executar** (ou o botão ▶ verde)

O ficheiro `nbactions.xml`, já incluído na raiz do projecto, configura a acção
"Executar" do NetBeans para chamar automaticamente o plugin do JavaFX — não precisas
de mexer em nenhuma propriedade do projecto nem apontar caminhos manualmente.

## 3. Como abrir no VS Code

1. Instala a extensão **"Extension Pack for Java"** (Microsoft)
2. Abre a pasta `smartcity-java` (a que tem o `pom.xml`)
3. O VS Code reconhece o `pom.xml` sozinho e configura o classpath automaticamente
4. Forma mais fiável de correr — terminal integrado (`` Ctrl+` ``):
   ```
   mvn javafx:run
   ```
   Alternativa: abrir `SmartCityApp.java` e usar o botão "Run" que aparece por cima do
   método `main` (funciona porque o Maven já colocou o JavaFX no classpath do projecto).

## 4. Como correr pelo terminal (qualquer sistema operativo)

A partir da pasta `smartcity-java` (onde está o `pom.xml`):
```bash
mvn javafx:run
```

---

## 5. Primeira execução — contas já criadas

O sistema já vem com **dados de exemplo em todos os módulos** (ver secção 8). Contas
prontas a testar:

| Perfil | Utilizador | Senha |
|---|---|---|
| Administrador | `admin` | `admin123` |
| Funcionário | `ivo.machel` | `func123` |
| Funcionário | `teresa.sengo` | `func123` |
| Cidadão | `joana` | `123456` |
| Cidadão | `carlos` | `123456` |
| Cidadão | `amelia` | `123456` |

Ao abrir a aplicação aparece o ecrã inicial com 4 opções: **Cidadão (entrar)**,
**Cidadão (registar)**, **Visitante** (sem conta) e **Funcionário/Administrador**.

Todos os dados ficam em ficheiros de texto na pasta `dados/`, na raiz do projecto.

---

## 6. Estrutura do projecto (Maven padrão)

```
smartcity-java/
├── pom.xml                    → dependências (JavaFX) e configuração do projecto
├── nbactions.xml              → configura o botão "Executar" do NetBeans
├── src/main/java/
│   ├── app/SmartCityApp.java  → ponto de entrada
│   ├── core/                  → Sessao, RepositorioFicheiro, Auditoria, Historico,
│   │                             Comentarios, Notificador, IATriagem (SIMULADA), Util
│   ├── model/                 → classes de modelo (Cidadao, Reclamacao, Licenca, ...)
│   └── ui/                    → TelaInicial, LoginView, MainView, painéis dos módulos
└── dados/                     → ficheiros de texto com os dados (já vem com exemplos)
```

## 7. Módulos incluídos

1. Cadastro de Cidadãos · 2. Licenciamento · 3. Reclamações e Ocorrências ·
4. Obras Públicas · 5. Recolha de Lixo · 6. Iluminação Pública · 7. Transporte Urbano ·
8. Emergências · 9. Estatísticas e Relatórios (Dashboard) · 10. Pagamentos e Taxas ·
11. Gestão de Utilizadores e Perfis (RBAC: ADMIN / FUNCIONARIO / CIDADAO) ·
12. Auditoria · 13. Notificações Internas · 14. Configurações do Sistema ·
15. Denúncias e Fiscalização Ativa · 16. Ordens de Trabalho · 17. Balcão por Vídeo ·
18. Apoio Social Ativo · 19. Consultas Públicas/Referendos Locais ·
20. Produtividade Operacional · 21. Simulador de Impacto Orçamental ·
22. Balcão Único de Requerimentos · 23. Carteira Municipal/Passes ·
24. Central Operacional · 25. Centro de Comando Executivo ·
26. Transparência, SLA e Relatório Executivo · 27. Avaliação de Serviços ·
28. Pesquisa Global · 29. Relatórios CSV/PDF · 30. QR/Código de Licenças

Mais o **Portal do Cidadão** (login próprio: CRM dos meus casos, balcão único,
carteira/passes, reclamações, denúncias, licenças, taxas, balcão por vídeo, apoio
social, votação pública, avaliação de serviços e notificações) e o **Portal Público**
para visitantes sem conta.

---

## 8. Funcionalidades avançadas — o que é real e o que é SIMULADO

Nota de honestidade técnica: coisas como GPS real de telemóvel, câmara ao vivo,
videochamada com intérprete, ou uma IA verdadeira **não são possíveis** numa aplicação
desktop como esta — pertencem a um ecossistema de apps móveis com backend na nuvem, fora
do âmbito de um projecto académico individual. Nada no sistema finge ser algo que não é;
tudo o que é simulado está identificado como tal, tanto no código como na interface.

### Funcionalidades reais (não simuladas)
- **Linha do tempo / histórico de estados** — `core/Historico.java`. Reclamações e
  Licenças guardam automaticamente cada mudança de estado (quem, quando, de→para),
  visível no botão "Ver Detalhes/Histórico" de cada módulo.
- **Anexar foto** — em Reclamações, permite anexar uma imagem real do computador
  (ficheiro local, não é câmara nem geolocalização de imagem).
- **Atribuição de responsável/departamento** — cada reclamação pode ser atribuída a um
  dos 10 departamentos municipais.
- **Comentários internos** — `core/Comentarios.java`. Notas trocadas "entre
  departamentos" em qualquer registo, visíveis apenas ao pessoal municipal.
- **Notificação automática ao cidadão** — `core/Notificador.java`. Sempre que o estado
  de uma reclamação ou licença muda, o cidadão dono do pedido recebe automaticamente
  uma notificação, visível na sua aba "Minhas Notificações".
- **Olho do Cidadão** — denúncias com categoria, localização textual, foto, prioridade,
  departamento e opção de anonimato. Denúncias anónimas entram no sistema sem ficarem
  associadas ao acompanhamento pessoal do cidadão.
- **Ordens de trabalho** — o funcionário pode gerar uma OT a partir de uma denúncia,
  preservando origem, prioridade, localização e foto "antes"; ao concluir, pode anexar
  foto "depois".
- **CRM do cidadão** — aba "Meus Casos" agrega reclamações, licenças, denúncias,
  requerimentos, passes, atendimentos e ordens de trabalho ligadas ao cidadão.
- **Consultas públicas** — o município cria consultas e o cidadão vota "Sim" ou "Não",
  com prevenção de voto repetido por consulta.
- **Pagamento de taxas com validação** — o cidadão pode submeter pagamento de uma taxa
  pendente informando método e referência/comprovativo. O funcionário valida no módulo
  de taxas e pode aprovar ou reprovar, gerando histórico e notificação ao cidadão.
- **Balcão Único de Requerimentos** — cidadão submete pedidos administrativos gerais;
  o sistema faz triagem simulada para departamento, prioridade e prazo.
- **Carteira Municipal/Passes** — cidadão compra/recarrega passe de transporte; o
  funcionário aprova, activa validade e notifica o cidadão.
- **Avaliação de serviços** — depois de um processo concluído, o cidadão pode dar nota
  de 1 a 5 e comentário, alimentando indicadores de satisfação.
- **Central Operacional** — fila única para o funcionário assumir e concluir pendências
  de vários módulos, em vez de procurar aba por aba.
- **Centro Executivo/Admin** — visão consolidada de backlog, SLA, receita validada,
  satisfação média, alertas sociais e produtividade por departamento.
- **Relatório de Transparência** — gera resumo executivo dos dados actuais e permite
  publicar um aviso geral aos cidadãos.
- **Pesquisa Global Inteligente** — pesquisa cidadãos, ruas/bairros, licenças, obras,
  denúncias, reclamações, requerimentos e passes numa única barra.
- **Relatórios CSV/PDF** — exporta reclamações, financeiro, obras, licenças, denúncias,
  passes e produtividade para a pasta `relatorios/`.
- **Workflow avançado de reclamações** — estados "Nova", "Em análise", "Em execução",
  "Concluída" e "Arquivada", com prioridade colorida e níveis "Muito urgente",
  "Urgente", "Normal" e "Baixa".
- **Localização em reclamações** — bairro, distrito e coordenadas/referência GPS.
- **QR/Código de validação de licenças** — cada licença possui código único e visualização
  de QR simulado para validação municipal.
- **Auditoria reforçada** — logs registam utilizador, data/hora, IP simulado, estado
  anterior e estado posterior quando aplicável.

### Funcionalidades SIMULADAS (identificadas como tal no código e na interface)
- **IA de Triagem — `core/IATriagem.java`.** Não usa nenhum serviço de IA real; aplica
  um conjunto de **10 regras de palavras-chave** (ex: "buraco" → Obras Públicas,
  "lixo" → Recolha de Lixo, "urgente"/"criança"/"perigo" → prioridade Alta) para sugerir
  automaticamente o departamento e a prioridade de uma reclamação submetida por um
  cidadão ou visitante — imitando o comportamento de uma triagem automática real.
- **Frota Municipal com GPS — `ui/PainelFrota.java`.** **10 veículos** municipais
  fictícios (2 camiões de lixo, 2 ambulâncias, 2 viaturas policiais, 2 camionetas de
  manutenção, 2 autocarros) com coordenadas simuladas (referência: Beira, Sofala). O
  botão "Simular Movimento" aplica um pequeno desvio aleatório às coordenadas para
  imitar GPS em tempo real. O ecrã mostra sempre o aviso "⚠ As posições são simuladas".
- **Balcão Único por Vídeo.** Regista pedidos, idioma, necessidade de Língua Gestual,
  estado, data agendada e link. A videochamada real não é implementada; o link é um
  campo de gestão para demonstração.
- **Apoio Social Ativo.** Regista cidadãos vulneráveis e gera alertas de bem-estar com
  base em última interação/consumo 24h. Não há integração real com água/luz; esses
  sinais são registados manualmente para simular o fluxo municipal.
- **Simulador de impacto orçamental.** Calcula projeções simples de custo acumulado,
  custo por família, trânsito e empregos diretos para apoiar a apresentação executiva.
- **Pagamentos municipais.** O fluxo de pagamento é demonstrativo: guarda método,
  referência/comprovativo e estado de validação. Não existe integração real com banco,
  POS, M-Pesa/E-Mola ou gateway financeiro.

---

## 9. Notas técnicas

- **Persistência em ficheiros de texto** (`dados/*.txt`), sem necessidade de MySQL/JDBC.
- **Igualdade por ID** em todos os modelos (`equals`/`hashCode`) — corrige um bug em
  que editar/remover um registo não persistia, porque o sistema comparava objectos por
  identidade de memória em vez de pelo identificador único.
- **RBAC** com 3 perfis: ADMIN, FUNCIONARIO e CIDADAO — cada um só vê o que lhe compete.
- **Referências geradas automaticamente** para reclamações (`REC-000004`), denúncias
  (`DEN-000004`), licenças (`LIC-000002`), atendimentos (`VID-000001`) e ordens de
  trabalho (`OT-000001`).
