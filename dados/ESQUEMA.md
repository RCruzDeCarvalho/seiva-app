# Como escrever dados/novidades.json

Este ficheiro é lido pela app Seiva. É escrito todos os dias pela tarefa agendada
e **nunca** deve ser editado à mão sem validar o JSON.

## Para que serve

O Ricardo é investigador (ecofisiologia e ecotoxicologia de briófitas, diatomáceas e crostas biológicas do solo).
Os cartões servem para ele **ficar informado sobre a investigação que se está a fazer** e daí tirar ideias para
projectos, teses de mestrado e doutoramento. **Não são para memorizar.** Cada cartão tem de ser um resumo
curto, fiel ao artigo, com o título exacto e uma ligação para o original.

## Regras de ouro

- **No máximo 3 cartões por dia**, todos com a mesma `data`: 2 de Biologia Vegetal
  (pelo menos 1 de Fisiologia Vegetal) e, quando houver um destaque realmente notável,
  1 de Biologia geral. Menos é melhor do que encher.
- Preferir trabalhos que se liguem a ecofisiologia, tolerância à dessecação, stress abiótico, briófitas,
  algas e diatomáceas, ecotoxicologia, fotossíntese e fluorescência da clorofila, solos e crostas biológicas.
- Português de Portugal, **grafia anterior ao Acordo Ortográfico de 1990**
  (acção, projecto, directo, facto, óptimo, protectora).
- Frases curtas e concretas. Sem jargão desnecessário. Nada de dois-pontos nem
  ponto e vírgula nos textos.
- **Nunca inventar** resultados, números, autores, revistas ou DOI. Só entra o que foi lido
  no resumo ou no texto do artigo. Se é só pré-publicação (bioRxiv), `fonte.tipo` é `preprint`.
- `fonte.titulo` é o **título exacto** do trabalho, na língua original, sem traduzir.
- `lacunas` só leva o que os **autores** dizem que falta fazer. Nunca opiniões tuas.
- `ideias` são sugestões tuas, concretas, para projectos ou teses. A app mostra-as como
  «Sugestões para explorar», marcadas como não vindas do artigo. Dar 2 ou 3, ou nenhuma se não houver
  ideia boa. Não encher.
- Manter neste ficheiro só os últimos 14 dias. Os mais antigos saem daqui, mas a app guarda tudo
  no telemóvel (arquivo e pesquisa), por isso nunca se perde nada.

## Estrutura

```json
{
  "atualizado": "2026-12-18",
  "itens": [
    {
      "id": "2026-12-18-1",
      "data": "2026-12-18",
      "tema": "fisiologia",
      "titulo": "Título curto e concreto, em português",
      "resumo": "Uma frase só, a ideia central.",
      "sintese": "4 a 5 frases curtas. O que fizeram, o que viram e porque interessa.",
      "passos": [
        {"icone": "sol", "rotulo": "Luz a mais"},
        {"icone": "raio", "rotulo": "Stress oxidativo"},
        {"icone": "folha", "rotulo": "Folha protege-se"}
      ],
      "numero": {"valor": "−40 %", "legenda": "o que isto mede, em poucas palavras"},
      "metodos": ["Espécie ou modelo usado", "Técnica principal"],
      "lacunas": ["O que os autores dizem que ainda falta perceber"],
      "ideias": ["Sugestão concreta 1", "Sugestão concreta 2"],
      "autores": "Silva A, Costa B et al.",
      "instituicoes": ["Universidade X", "Instituto Y"],
      "fonte": {
        "tipo": "artigo",
        "titulo": "Título exacto do artigo na língua original",
        "revista": "Nome da revista",
        "ano": 2026,
        "doi": "10.xxxx/xxxx",
        "url": ""
      },
      "imagem_url": null
    }
  ]
}
```

- `tema`: `fisiologia`, `botanica` ou `destaque`.
- `resumo`: uma frase. Aparece na lista e no topo do cartão.
- `sintese`: 4 a 5 frases curtas, pode seleccionar-se e copiar-se para uma nota.
- `passos`: de 3 a 4, é a infografia (causa, mecanismo, efeito). Rótulos com no máximo 3 palavras.
- `numero`: opcional. Só quando há um número no artigo que ajuda a perceber. Caso contrário `null`.
- `metodos`: até 4 linhas curtas com espécies, modelos e técnicas.
- `lacunas`: até 3 linhas, só o que os autores admitem.
- `ideias`: até 3 linhas.
- `autores`: primeiros autores e «et al.». `instituicoes`: até 3.
- `fonte.tipo`: `artigo`, `preprint` ou `projecto`. A ligação é feita com o `doi` (`https://doi.org/…`)
  ou, se não houver, com o `url`. Pelo menos um dos dois deve estar preenchido.
- `imagem_url`: opcional. Deixar `null` se não houver uma imagem livre e fiável.
- `exemplo`: não usar (só nos cartões de exemplo da app).

## Ícones disponíveis para `passos[].icone`

sol, agua, gota, folha, relva, arvore, floresta, flor, planta, celula, ciencia, calor,
raio, vento, nuvem, tempo, aviso, sobe, desce, terra, mundo, ideia, olho
