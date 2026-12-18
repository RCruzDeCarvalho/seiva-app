# Seiva

App Android para ficar a par das novidades em Biologia Vegetal (com foco em Fisiologia Vegetal),
feita para ler pouco, ver muito e fixar.

- **Hoje** mostra no máximo 3 cartões por dia. Cada um tem um esquema visual, uma frase e uma ideia para reter.
- **Fixar** repete, de vez em quando e em pequenas doses, as perguntas dos cartões que já percebeste.
- **Arquivo** guarda os dias anteriores, sem atrasos nem contagens.

As novidades vêm de `dados/novidades.json`, escrito todos os dias por uma tarefa agendada (ver `dados/ESQUEMA.md`).
Sem rede, a app usa os últimos cartões guardados no telemóvel.

Cada push em `main` (fora de `dados/`) compila o APK e publica uma release como `seiva-vX.Y.apk`.

## Arquivo e pesquisa

A app junta no telemóvel todos os cartões que já chegaram, nunca apaga. No **Arquivo** ficam arrumados por semana
(segunda a domingo). A semana corrente está aberta e as anteriores fechadas. A pesquisa ignora acentos e
maiúsculas, procura no título, resumo, pontos, pergunta e fonte, e pode filtrar-se por tema.
