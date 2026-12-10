# Trabalho prático Java: Estudo de caso JvOS

Sistemas Operacionais (HTOSIOP), IFSP Câmpus Hortolândia

Execução e análise das classes do **JvOS_v0** (mini "hipervisor" didático em Java) com base nos
slides do Deitel (programação concorrente, cap. 6) e no Silberschatz (cap. 3, processos/IPC e
cap. 12, implementação de sistema de arquivos).

O relatório completo, com os prints de execução, está em
[`relatorio/Relatorio_JvOS.pdf`](relatorio/Relatorio_JvOS.pdf).

## Estrutura

| Pasta | Conteúdo |
|---|---|
| `JvOS_v0/` | Projeto Eclipse fornecido na atividade, **sem alterações** |
| `extras/src/` | Testes próprios usados para comparar com os slides e com o livro |
| `scripts/` | `compilar.ps1` (compila tudo) e `demo_prints.ps1` (roda os cenários e tira os prints) |
| `prints/` | Prints das execuções |
| `logs/` | Saída em texto de execuções repetidas (10× o `CircularBufferTest`, `sync-test` simples e duplo) |
| `relatorio/` | Relatório em PDF e o HTML de origem |

## Como rodar

Precisa de JDK 21 (testado com OpenJDK 21.0.13 no Windows 11).

```powershell
.\scripts\compilar.ps1
cd JvOS_v0
java -cp bin jvos.Main
```

No shell `jvos>` os comandos que existem são `help`, `fs-test`, `sync-test` e `exit`
(`ps` e `mem` aparecem no `help`, mas não estão implementados).

Testes próprios (rodar de dentro de `JvOS_v0`):

```powershell
java -cp "bin;..\extras\bin" testes.CircularBufferTest      # Fig. 6.7 dos slides do Deitel
java -cp bin SilberSchatz.ch3.message.Test                  # Silberschatz cap. 3
java -cp "bin;..\extras\bin" testes.MensagensProdCons       # Figs. 3.9/3.10 com threads
java -cp "bin;..\extras\bin" testes.TesteDisco              # Disk e JavaFileSystem (cap. 12)
java -cp "bin;..\extras\bin" SilberSchatz.ch11.TesteInode preencher
```

Observação: os fontes do JvOS estão em ISO-8859-1; compilar sem `-encoding ISO-8859-1`
dá erro de "unmappable character" no JDK 18 ou mais novo (padrão UTF-8).
