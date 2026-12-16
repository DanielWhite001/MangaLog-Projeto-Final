# MangáLog

**Daniel Fontes de Jesus Freitas · Turma G101662**

Aplicativo Android em Java para registrar leituras de mangás, dar notas e escrever resenhas. Os dados ficam salvos no aparelho em um banco SQLite.

## Diário de desenvolvimento

### Por que o cartão aparecia vazio?

Ao abrir o arquivo `item_review.xml` no Android Studio, achei que tinha configurado o cartão errado. Levei alguns minutos para entender o que estava acontecendo. Foi um engano meu. Os três campos de texto estavam vazios porque a prévia ainda não tinha dados de exemplo.

Com o atributo `tools:text`, consegui visualizar o título, a nota e o resumo no editor. Esses exemplos aparecem apenas na prévia do Android Studio e não são gravados no banco. No aplicativo, o `ReviewAdapter` ficará responsável por preencher os cartões com as resenhas salvas.

### Erro de compilação no AndroidManifest.xml

Ao registrar a `EditorActivity`, removi por engano a tag de abertura da `MainActivity`. O bloco `<intent-filter>` ficou diretamente dentro de `<application>`, e a tag `</activity>` ficou sem a abertura correspondente. O Gradle não conseguiu interpretar o XML e interrompeu a compilação na tarefa `:app:processDebugMainManifest`.

Para corrigir o erro, restaurei a abertura da `MainActivity` antes do `<intent-filter>`. Assim, a ação `MAIN` e a categoria `LAUNCHER` voltaram a ficar dentro da tela que deve abrir ao tocar no ícone do aplicativo. A `EditorActivity` ficou em uma declaração separada, com `android:exported="false"`, pois o próprio app abre o formulário.

Após a [correção no Manifest](https://github.com/DanielWhite001/MangaLog-Projeto-Final/commit/76fdfddff789b24a042bb6aba0dd9187ca859072), a compilação e os testes unitários passaram. A inspeção do APK com a ferramenta `aapt` confirmou que a `MainActivity` estava registrada como tela inicial.
