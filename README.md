# DynDNS Monitor

Utilitário Android para forçar um servidor DNS específico ao abrir aplicativos selecionados. O sistema monitora o foco do dispositivo e ativa uma interface de rede local (VPN) assim que o app alvo entra em primeiro plano, restaurando o estado original ao sair.

## Como funciona

O app resolve o problema de falta de controle granular de DNS por aplicativo no Android utilizando duas frentes principais:

1. **Detecção de Foco:** Um loop de monitoramento baseado no `UsageStatsManager` verifica a cada 500ms qual pacote está no topo da pilha de atividades.
2. **Interceptação de DNS:** Ao detectar o pacote configurado, o app levanta um `VpnService` que cria uma interface TUN local. Esta interface injeta um servidor DNS customizado no sistema, mas permite que o tráfego de dados continue fluindo normalmente (via `allowBypass` ou roteamento padrão, dependendo da necessidade de interceptação).

## Stack Técnica

- **Linguagem:** Kotlin + Coroutines para concorrência no serviço de monitoramento.
- **UI:** Jetpack Compose com Material 3.
- **Engine:** `VpnService` para controle de rede e `UsageStatsManager` para eventos de ciclo de vida do sistema.
- **Arquitetura:** Camadas simples (Data/Domain/Presentation) para manter o código limpo e desacoplado.

## Permissões Necessárias

Para operar em background e detectar apps, são necessárias duas permissões críticas que devem ser concedidas manualmente:

* **Acesso ao Uso (Usage Access):** Permite ler os eventos de atividade do sistema.
* **Confiança na VPN:** Diálogo do sistema Android que autoriza a criação do túnel de rede.

O serviço está configurado com o tipo `specialUse` para respeitar as diretrizes do Android 14+ e evitar ser morto pelo sistema durante o uso intenso.

## Estrutura do Código

```text
br.com.yotha.dyndns
├── data
│   ├── receiver     # BootReceiver para persistência após reinicialização.
│   ├── repository   # Gestão de preferências e estado salvo.
│   └── service      # Core: LocalDnsVpnService e loop de monitoramento.
├── domain           # Modelos de configuração e enums de estado.
└── presentation     # ViewModel e UI (Compose).
```

## Configuração de Desenvolvimento

1. Abra o projeto no **Android Studio**.
2. Certifique-se de que o dispositivo de teste tem as permissões de desenvolvedor ativas.
3. Configure o IP do servidor DNS (ex: `1.1.1.1`) e o pacote alvo (ex: `com.android.chrome`) na tela principal.
4. Ative o monitoramento e valide através do ícone de chave na barra de status ao abrir o app configurado.

---
**YOTHA**
