# BlockUnknown

Bloqueia chamadas de números que não estão nos seus contatos.

## Arquivos do projeto

```
app/src/main/
├── AndroidManifest.xml
├── java/com/pimenta/blockunknown/
│   ├── BlockingService.kt   ← lógica de bloqueio (core)
│   └── MainActivity.kt      ← tela de status e ativação
└── res/
    ├── layout/activity_main.xml
    └── values/themes.xml
app/build.gradle
```

## Como rodar

1. Abra o Android Studio → **New Project from existing source** → aponte para esta pasta
2. Aguarde o Gradle sync
3. **Run** no G34 (USB debug ligado)

## Primeira vez no celular

1. Abra o app
2. Toque **"Conceder acesso aos contatos"** → permite
3. Toque **"Ativar serviço de triagem"** → o Android pergunta se quer usar *BlockUnknown* como serviço de triagem → confirma
4. Status deve mostrar 🟢

## Como funciona

`BlockingService` estende `CallScreeningService`. A cada chamada entrante o Android chama `onScreenCall()` antes de tocar.

### Ordem de Bloqueio:
1. **Números de Teste**: Se o número estiver na lista de teste (gerenciada na tela principal), ele é bloqueado imediatamente, mesmo que seja um contato.
2. **Contatos**: O serviço faz um `PhoneLookup` na agenda — se achar o número, a chamada é permitida.
3. **Desconhecidos/Ocultos**: Se não for contato nem número de teste, a chamada é rejeitada silenciosamente.

## Funcionalidades Extra
- **Lista de Teste**: Adicione e remova números para validar o bloqueio manualmente.
- **Normalização Inteligente**: O app reconhece números com ou sem DDD, com ou sem +55 e com ou sem o "0" inicial.
- **Ícone Personalizado**: Identidade visual com o tema de Pimenta.

## Desativar

Configurações → Apps → Telefone padrão → Triagem de chamadas → trocar de volta para o padrão.
