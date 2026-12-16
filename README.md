# MangáLog

**Daniel Fontes de Jesus Freitas · Turma G101662**

Aplicativo Android em Java para registrar leituras de mangás, dar notas e escrever resenhas. Os dados ficam salvos no aparelho em um banco SQLite.

## Diário de desenvolvimento

### Por que o cartão aparecia vazio?

Ao abrir o arquivo `item_review.xml` no Android Studio, achei que tinha configurado o cartão errado. Levei alguns minutos para entender o que estava acontecendo. Foi um engano meu. Os três campos de texto estavam vazios porque a prévia ainda não tinha dados de exemplo.

Com o atributo `tools:text`, consegui visualizar o título, a nota e o resumo no editor. Esses exemplos aparecem apenas na prévia do Android Studio e não são gravados no banco. No aplicativo, o `ReviewAdapter` ficará responsável por preencher os cartões com as resenhas salvas.
