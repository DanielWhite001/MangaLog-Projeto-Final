# MangáLog

**Daniel Fontes de Jesus Freitas · Turma G101662**

**Tema — Resenhas de mangás**

O MangáLog é uma estante pessoal. Para registrar uma leitura, digite o título do mangá, dê uma nota de 1 a 10 e escreva sua opinião. As resenhas ficam no aparelho e podem ser consultadas sem internet.

## Como usar

1. Toque em **+ Nova Review**, preencha os três campos e toque em **Salvar Review**.
2. Toque em um cartão para editar a resenha. **Voltar para Minhas leituras** sai sem salvar as alterações.
3. Para apagar uma resenha, abra o cartão, toque em **Excluir Review** e confirme. Se escolher **Cancelar**, a resenha continua na estante.

## Telas

A estante começa vazia. As imagens mostram exemplos no emulador Android API 37.

| Minhas leituras | Nova Review |
| :---: | :---: |
| <img src="docs/capturas/estante.png" width="260" alt="Três mangás em ordem alfabética com notas e resumos"> | <img src="docs/capturas/cadastro.png" width="260" alt="Formulário vazio com campos de título, nota e opinião"> |
| **Editar Review** | **Confirmar exclusão** |
| <img src="docs/capturas/edicao.png" width="260" alt="Edição da review de One Piece com nota 10"> | <img src="docs/capturas/exclusao.png" width="260" alt="Diálogo com as opções Cancelar e Excluir"> |

## Como rodar no Android Studio

1. Baixe e extraia o ZIP do GitHub ou clone o repositório. Abra a pasta que contém `settings.gradle.kts`.
2. Use o JDK 25 para executar o Gradle e instale o SDK 37. O app foi escrito em Java 11 com telas em XML.
3. Aguarde o Android Studio baixar as dependências e sincronizar o projeto.
4. Selecione **app**, escolha um emulador ou celular com Android 7.0 ou superior e clique em **Run**.

## Requisitos e matriz de rastreabilidade

Cada linha mostra o que o app deve fazer, quais classes cuidam disso e como conferir o resultado.

| Requisito | Classes | Teste |
| --- | --- | --- |
| RF01 · O app deve salvar título, nota e opinião. | EditorActivity, Validador, ReviewDAO | T1, T3 |
| RF02 · O app deve listar as resenhas por título e mostrar o total. | MainActivity, ReviewAdapter, ReviewDAO | T2, M1 |
| RF03 · O app deve abrir a resenha escolhida pelo seu número de identificação (ID). | ReviewAdapter, MainActivity, EditorActivity, ReviewDAO | T2, T3 |
| RF04 · O app deve editar só a resenha escolhida, mesmo que outra tenha o mesmo título. | EditorActivity, ReviewDAO | T1, T2, T3 |
| RF05 · O app deve pedir confirmação antes de excluir e respeitar o cancelamento. | EditorActivity, ReviewDAO | T3 |
| RF06 · O app deve recusar campos em branco, títulos com mais de 100 caracteres, opiniões com mais de 2.000 e notas fora dos inteiros de 1 a 10. | Validador, DadosInvalidosException | T1 |
| RF07 · O app deve manter o rascunho ao girar a tela e as resenhas salvas ao girar ou reabrir o app. | EditorActivity, MainActivity, Banco, ReviewDAO | T2, T3, M2 |
| RF08 · O app deve avisar o leitor se o banco falhar e registrar o erro no Logcat. | ErroBanco, MainActivity, EditorActivity | M3 |

## Como foi testado

Os **10 testes automáticos passaram**. Seis rodam no computador e quatro foram executados no emulador API 37 com um banco separado.

| Grupo | O que verifica |
| --- | --- |
| T1 · [ValidadorTest](app/src/test/java/com/example/projetofinal/ValidadorTest.java) | Seis testes das regras de preenchimento e da identificação da resenha. |
| T2 · [ReviewDAOTest](app/src/androidTest/java/com/example/projetofinal/ReviewDAOTest.java) | Um teste de gravação, reabertura, ordem, edição e exclusão no SQLite. |
| T3 · [EditorTest](app/src/androidTest/java/com/example/projetofinal/EditorTest.java) | Três testes de tela para voltar sem salvar, recuperar um rascunho e cadastrar, editar e excluir. |

<details>
<summary>Ver os seis testes unitários e como repetir os testes</summary>

| Método JUnit | Requisito | O que confere |
| --- | --- | --- |
| `limpaCamposEPreservaId` | RF01, RF04 | Remove espaços das pontas e mantém o ID. |
| `aceitaLimites` | RF06 | Aceita nota 1, título de 100 caracteres e opinião de 2.000. |
| `contaPontosDeCodigoNosLimites` | RF06 | Conta 📚 uma vez e recusa um caractere a mais. |
| `rejeitaNotasInvalidas` | RF06 | Recusa notas ausentes, decimais, por extenso ou fora da faixa. |
| `rejeitaTituloInvalido` | RF06 | Recusa título vazio ou comprido demais. |
| `rejeitaTextoInvalido` | RF06 | Recusa opinião vazia ou comprida demais. |

No PowerShell, na pasta do projeto, execute `.\gradlew.bat testDebugUnitTest`. Para os testes de tela e banco, conecte um emulador de teste com a estante vazia e execute `.\gradlew.bat connectedDebugAndroidTest`.

</details>

### Testes manuais

- **M1 — Lista.** Cadastre Sol e depois Lua. Confira se o total é 2 e se Lua aparece primeiro.
- **M2 — Dados salvos.** Gire a tela, force a parada do app sem limpar os dados e abra de novo. No emulador, Lua e Sol continuaram com as notas 10 e 8.
- **M3 — Erro no banco.** Em uma cópia de teste, uma pasta ocupou o lugar do arquivo do banco. A tela continuou aberta e o Logcat registrou o erro com a tag `MangaLog`. A mensagem para o leitor foi “Erro ao carregar as reviews.”

## Defeito corrigido com o depurador

**Sintoma.** O app recusava um título com 99 letras A e o emoji 📚, mesmo dentro do limite de 100.

**Causa.** O depurador Java (`jdb`) mostrou o problema na verificação do título em `Validador.validar`. O método `length()` retornava 101 porque 📚 ocupa duas unidades na forma como o Java guarda o texto.

**Correção.** O método `tamanho` passou a usar `codePointCount` no título e na opinião. Assim, 📚 conta uma vez. O [teste da correção](https://github.com/DanielWhite001/MangaLog-Projeto-Final/commit/d3d09f0) confirmou que o título foi aceito e que uma letra a mais foi recusada.

<details>
<summary>Outras anotações do desenvolvimento</summary>

### Por que o cartão aparecia vazio?

Ao abrir o arquivo `item_review.xml` no Android Studio, achei que tinha configurado o cartão errado. Levei alguns minutos para entender o que estava acontecendo. Foi um engano meu. Os três campos de texto estavam vazios porque a prévia ainda não tinha dados de exemplo.

Com o atributo `tools:text`, consegui visualizar o título, a nota e o resumo no editor. Esses exemplos aparecem apenas na prévia do Android Studio e não são gravados no banco. No aplicativo, o `ReviewAdapter` é responsável por preencher os cartões com as resenhas salvas.

### Erro de compilação no AndroidManifest.xml

Ao registrar a `EditorActivity`, removi por engano a tag de abertura da `MainActivity`. O bloco `<intent-filter>` ficou diretamente dentro de `<application>`, e a tag `</activity>` ficou sem a abertura correspondente. O Gradle não conseguiu interpretar o XML e interrompeu a compilação na tarefa `:app:processDebugMainManifest`.

Para corrigir o erro, restaurei a abertura da `MainActivity` antes do `<intent-filter>`. Assim, a ação `MAIN` e a categoria `LAUNCHER` voltaram a ficar dentro da tela que deve abrir ao tocar no ícone do aplicativo. A `EditorActivity` ficou em uma declaração separada, com `android:exported="false"`, pois o próprio app abre o formulário.

Após a [correção no Manifest](https://github.com/DanielWhite001/MangaLog-Projeto-Final/commit/76fdfddff789b24a042bb6aba0dd9187ca859072), a compilação e os testes unitários passaram. A inspeção do APK com a ferramenta `aapt` confirmou que a `MainActivity` estava registrada como tela inicial.

</details>
