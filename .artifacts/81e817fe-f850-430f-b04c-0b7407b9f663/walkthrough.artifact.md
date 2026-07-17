# Walkthrough - DynDNS Monitor

O aplicativo DynDNS Monitor foi implementado com sucesso, seguindo as diretrizes de Clean Architecture e os requisitos técnicos solicitados.

## Funcionalidades Implementadas

### 1. Monitoramento Inteligente
- **ForegroundMonitorService:** Um serviço de primeiro plano (Foreground Service) que roda continuamente, monitorando as transições de aplicativos do usuário.
- **AppUsageDetector:** Utiliza o `UsageStatsManager` para detectar com precisão quando o aplicativo alvo entra em foco, com um intervalo de 500ms.

### 2. VPN com DNS Customizado
- **LocalDnsVpnService:** Implementação de `VpnService` que cria uma interface de rede local (TUN) apenas para redirecionar consultas DNS para o IP configurado.
- **Isolamento:** A VPN é ativada apenas quando o app alvo está em primeiro plano e é desativada imediatamente ao sair.

### 3. Interface Moderna (Jetpack Compose)
- **Painel de Controle:** Permite configurar o IP do DNS e o pacote do aplicativo alvo (ex: `com.instagram.android`).
- **Gestão de Permissões:** Botão dedicado para guiar o usuário até as configurações de "Acesso ao Uso", essencial para o funcionamento do app.

### 4. Resiliência e Segurança
- **BootReceiver:** Reinicia o monitoramento automaticamente após o reboot do dispositivo, caso estivesse ativo.
- **Idempotência:** Garantia de que múltiplas chamadas de ativação não criem interfaces duplicadas ou vazamentos de recursos.

## Estrutura do Projeto (Atualizada)

- **Package Base:** `br.com.yotha.dyndns`
- `domain/model/`: Definições de estado (`VpnStatus`) e configuração (`AppMonitoringConfig`).
- `data/service/`: Lógica central do `VpnService` e do monitor de apps.
- `data/repository/`: Persistência de configurações via `PreferencesManager`.
- `presentation/`: Activity principal, ViewModel e telas em Compose.

## Como Testar

1. **Configuração:** Insira o IP do DNS desejado e o ID do pacote do aplicativo que você deseja monitorar.
2. **Permissões:** Clique em "Conceder Acesso ao Uso" e autorize o app nas configurações do Android.
3. **Ativação:** Clique em "Iniciar Monitoramento".
4. **Validação:** Abra o aplicativo alvo. Você verá um ícone de chave (VPN) aparecer na barra de status. Ao sair do app, o ícone desaparecerá.

> [!IMPORTANT]
> **Nota sobre Android 14+:**
> O serviço de monitoramento está configurado como `FOREGROUND_SERVICE_TYPE_SPECIAL_USE`, garantindo que o sistema não o interrompa agressivamente, conforme as políticas mais recentes do Google.

> [!WARNING]
> **Diálogo de VPN:**
> Na primeira ativação, o Android exibirá um diálogo de sistema perguntando se você confia no aplicativo para criar uma conexão VPN. Isso é um requisito de segurança do Android.
