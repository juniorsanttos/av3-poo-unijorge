# Urna Cidadã — Back-end (Pessoa 2)

Camada de regras de negócio e persistência do simulador de urna eletrônica
(Java 17+, Cloud Firestore). A interface Swing (Pessoa 3) só precisa conversar com a classe `Urna`.

## Estrutura

```
src/main/java/br/unijorge/urnacidada/
├── model/        Candidato (abstrata), CandidatoProporcional, CandidatoMajoritario,
│                 Cargo, TipoCargo, TipoVoto, Voto
├── service/      Urna (lógica da votação), SituacaoTela, Apuracao, ResultadoCargo
├── repository/   CandidatoRepository, VotoRepository (interfaces), RepositorioException
│   ├── firebase/ FirebaseConfig, CandidatoRepositoryFirebase, VotoRepositoryFirebase
│   └── memoria/  versões em memória (para testar sem internet)
└── app/          SistemaUrna (ponto de entrada), CandidatosFicticios,
                  CadastrarCandidatosNoFirebase (main), TesteConsole (main)
```

## Configurar o Firebase (uma vez)

1. Acesse o [console do Firebase](https://console.firebase.google.com), crie um projeto.
2. No menu *Build* (Criar) → *Firestore Database* → **Criar banco de dados** (região `southamerica-east1` / São Paulo é a mais próxima).
3. *Configurações do projeto* (engrenagem) → aba **Contas de serviço** → **Gerar nova chave privada**.
4. Salve o arquivo baixado como `config/serviceAccountKey.json` (dentro desta pasta do projeto).
5. Rode a classe `CadastrarCandidatosNoFirebase` (cria a coleção `candidatos`).
   Com Maven: `mvn compile exec:java -Dexec.mainClass=br.unijorge.urnacidada.app.CadastrarCandidatosNoFirebase`

> **A chave é secreta.** O `.gitignore` já bloqueia `config/*.json`; confira com `git status` antes do primeiro commit.
> Como o acesso é feito pelo Admin SDK (chave de serviço), as regras de segurança do Firestore não se aplicam a este programa.

## Testar sem Firebase e sem tela

Rode `TesteConsole` (simula 3 eleitores e confere a apuração). Esperado: `TODOS OS TESTES PASSARAM`.

## Contrato com a interface (Pessoa 3)

```java
SistemaUrna sistema = SistemaUrna.emMemoria();        // testar a tela sem internet
// SistemaUrna sistema = SistemaUrna.comFirebase();   // grava no Firestore
// SistemaUrna sistema = SistemaUrna.criarComFallback(); // tenta Firebase; se falhar, usa memória
Urna urna = sistema.getUrna();

// Botões do teclado
urna.digitar(7);          // 0 a 9      -> boolean (false = tecla ignorada)
urna.votarEmBranco();     // BRANCO     -> só vale com campo vazio
urna.corrige();           // CORRIGE
urna.confirma();          // CONFIRMA   -> false se o número está incompleto; pode lançar RepositorioException

// O que desenhar na tela (ler depois de cada clique)
urna.getCargoAtual().getNome();        // "Vereador" / "Prefeito"
urna.getQuantidadeDigitos();           // 5 ou 2 (quantas caixinhas mostrar)
urna.getDigitosFormatados();           // "91___"
urna.getSituacao();                    // AGUARDANDO_NUMERO, DIGITANDO, CANDIDATO_ENCONTRADO,
                                       // NUMERO_NAO_CADASTRADO, VOTO_BRANCO, VOTACAO_FINALIZADA
urna.getCandidatoSelecionado();        // Optional<Candidato>: nome, partido; Prefeito: ((CandidatoMajoritario) c).getNomeVice()
urna.isFinalizada();                   // true => mostrar "FIM"
urna.iniciarNovaVotacao();             // próximo eleitor

// Tela de resultado
List<ResultadoCargo> resultados = sistema.getApuracao().apurarTodos();
sistema.zerarVotos();                  // limpa os votos entre uma turma e outra
sistema.encerrar();                    // ao fechar a janela
```

Dicas para a tela:
- Trate `RepositorioException` (internet caiu / Firebase) com um `JOptionPane`; o eleitor pode apertar CONFIRMA de novo, nada se perde.
- O último `confirma()` grava no Firestore e pode demorar. Se a tela travar, chame-o dentro de um `SwingWorker`.
- Se a oficina for em escola com internet ruim, use `criarComFallback()`.

## Estrutura no Firestore

| Coleção | Id do documento | Campos |
|---|---|---|
| `candidatos` | `VEREADOR_91123` (cargo + número) | `cargo`, `tipo`, `numero`, `nome`, `partido` e, no majoritário, `nomeVice` |
| `votos` | aleatório (gerado pelo Firestore) | `cargo`, `tipo` (CANDIDATO/BRANCO/NULO), `numero` (vazio em branco/nulo) |

O voto **não guarda eleitor nem horário**: não há como ligar um voto a uma pessoa (sigilo do voto).
Os dois votos de um eleitor são gravados juntos, só depois do último CONFIRMA (lote "tudo ou nada").

## Os 4 pilares da POO (para o trabalho)

| Pilar | Onde aparece |
|---|---|
| **Abstração** | `Candidato` é abstrata (modela o que todo candidato tem); `CandidatoRepository` e `VotoRepository` são interfaces: a `Urna` não sabe se os dados estão no Firebase ou na memória |
| **Encapsulamento** | Atributos `private` com getters/setters validados (`setNome`, `setPartido`, `setNomeVice` lançam erro se vazios); `numero` e `cargo` só têm getter; `Voto` é imutável (nada de setters: voto confirmado não muda) |
| **Herança** | `CandidatoProporcional` e `CandidatoMajoritario` estendem `Candidato` e reaproveitam nome, partido, número e cargo |
| **Polimorfismo** | `getDescricaoNaUrna()`, `getTipo()` e `toMap()` são sobrescritos em cada subclasse; a `Urna` e os repositórios tratam qualquer `Candidato` sem `instanceof`. Também há polimorfismo por interface: `SistemaUrna` troca Firebase por memória sem mudar a `Urna` |

## Candidatos fictícios (apartidário)

Partidos temáticos sem ligação com legendas reais: PDA 91, PCT 92, PTP 93, PDV 94.
Vereadores: 91123, 92234, 93345, 94456. Prefeitos: 91, 92, 93, 94. Edite em `CandidatosFicticios.java` e rode `CadastrarCandidatosNoFirebase` de novo.

## Problemas comuns

- *Não foi possível ler a chave do Firebase*: o arquivo precisa estar em `config/serviceAccountKey.json`, relativo à pasta de onde o programa é executado (a raiz do projeto).
- *tempo esgotado: verifique a internet*: sem conexão ou Firestore ainda não criado no console.
- Aviso `SLF4J: No SLF4J providers`: é só o log do Firebase, pode ignorar.
