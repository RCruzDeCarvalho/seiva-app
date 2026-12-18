# Seiva

App Android para ficar a par da investigação em Biologia Vegetal (com foco em Fisiologia Vegetal),
guardar ideias e organizá-las em cadernos.

- **Hoje** mostra no máximo 3 cartões por dia. Cada um tem uma infografia, um resumo curto, métodos e espécies,
  o que os autores dizem que falta fazer, sugestões para explorar, quem fez e o link para o trabalho com o título original.
- **Arquivo** guarda os dias anteriores, arrumados por semana, e tem pesquisa.
- **Notas** são cadernos que crias tu. Num cartão, «Guardar em nota» cria uma nota com o texto já preenchido
  e «Copiar» põe tudo na área de transferência. As notas gravam sozinhas.

As novidades vêm de `dados/novidades.json`, escrito todos os dias por uma tarefa agendada (ver `dados/ESQUEMA.md`).
Sem rede, a app usa os cartões guardados no telemóvel.

Cada push em `main` (fora de `dados/`) compila o APK e publica uma release como `seiva-vX.Y.apk`.

## Arquivo e pesquisa

A app junta no telemóvel todos os cartões que já chegaram, nunca apaga. No **Arquivo** ficam arrumados por semana
(segunda a domingo). A pesquisa ignora acentos e maiúsculas, exige todas as palavras, procura no título, resumo,
síntese, métodos, ideias, autores, instituições e no título do artigo, e pode filtrar-se por tema.
Nas **Notas** a pesquisa procura no título e no texto.
