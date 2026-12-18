# Como escrever dados/novidades.json

Este ficheiro é lido pela app Seiva. É escrito todos os dias pela tarefa agendada
e **nunca** deve ser editado à mão sem validar o JSON.

## Regras de ouro (a pessoa tem ADHD e quer memorizar)

- **No máximo 3 cartões por dia**, todos com a mesma `data`: 2 de Biologia Vegetal
  (pelo menos 1 de Fisiologia Vegetal) e, quando houver um destaque realmente notável,
  1 de Biologia geral. Menos é melhor do que encher.
- Português de Portugal, **grafia anterior ao Acordo Ortográfico de 1990**
  (acção, projecto, directo, facto, óptimo, protectora).
- Frases curtas e concretas. Sem jargão desnecessário. Nada de dois-pontos nem
  ponto e vírgula nos textos.
- **Nunca inventar** resultados, números, revistas ou DOI. Só entra o que foi lido
  no resumo ou no texto do artigo. Se o artigo é só pré-publicação (bioRxiv), dizê-lo em `fonte.revista`.
- Manter neste ficheiro só os últimos 14 dias. Os mais antigos saem daqui, mas a app guarda tudo no telemóvel (arquivo e pesquisa), por isso nunca se perde nada.

## Estrutura

```json
{
  "atualizado": "2026-12-18",
  "itens": [
    {
      "id": "2026-12-18-1",
      "data": "2026-12-18",
      "tema": "fisiologia",
      "titulo": "Título curto e concreto",
      "resumo": "Uma frase só, a ideia central.",
      "passos": [
        {"icone": "sol", "rotulo": "Luz a mais"},
        {"icone": "raio", "rotulo": "Stress oxidativo"},
        {"icone": "folha", "rotulo": "Folha protege-se"}
      ],
      "numero": {"valor": "−40 %", "legenda": "o que isto mede, em poucas palavras"},
      "pontos": [
        {"titulo": "O que fizeram", "texto": "…"},
        {"titulo": "O que viram", "texto": "…"},
        {"titulo": "Porque interessa", "texto": "…"}
      ],
      "gancho": "Frase curta, visual e fácil de lembrar.",
      "pergunta": "Pergunta de memorização com resposta curta?",
      "resposta": "A resposta curta.",
      "fonte": {"revista": "Nome da revista", "ano": 2026, "doi": "10.xxxx/xxxx", "url": ""},
      "imagem_url": null
    }
  ]
}
```

- `tema`: `fisiologia`, `botanica` ou `destaque`.
- `passos`: de 3 a 4, é o esquema visual (causa → mecanismo → efeito). Rótulos com no máximo 3 palavras.
- `numero`: opcional. Só quando há um número no artigo que ajuda a fixar. Caso contrário `null`.
- `pontos`: no máximo 3, cada texto com no máximo 2 frases curtas.
- `gancho`: a frase para reter. Uma imagem mental ou uma comparação ajuda.
- `pergunta` / `resposta`: alimentam a aba Fixar (repetição espaçada). Uma só ideia por pergunta.
- `imagem_url`: opcional. Deixar `null` se não houver uma imagem livre e fiável.
- `exemplo`: não usar (só nos cartões de exemplo da app).

## Ícones disponíveis para `passos[].icone`

sol, agua, gota, folha, relva, arvore, floresta, flor, planta, celula, ciencia, calor,
raio, vento, nuvem, tempo, aviso, sobe, desce, terra, mundo, ideia, olho
