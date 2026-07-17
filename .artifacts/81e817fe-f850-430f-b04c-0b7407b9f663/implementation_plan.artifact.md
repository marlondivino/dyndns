# Plano de Implementação - Refatoração de Package

Este plano descreve as etapas para alterar o nome do pacote base de `com.example.dyndns` para `br.com.yotha.dyndns`.

## User Review Required

> [!IMPORTANT]
> **Impacto no Projeto:**
> Esta mudança afeta quase todos os arquivos de código-fonte, configurações de build e o ID único do aplicativo na Play Store.

## Proposed Changes

### [Build & Config]

#### [MODIFY] [build.gradle.kts](file:///C:/Workspace/YOTHA/Projetos/dyndns/app/build.gradle.kts)
Alterar `namespace` e `applicationId` para `br.com.yotha.dyndns`.

---

### [Source Code]

#### [MOVE & MODIFY] Todos os arquivos em `src/main/java`, `src/test/java` e `src/androidTest/java`
- Mover os arquivos da estrutura de diretórios `com/example/dyndns` para `br/com/yotha/dyndns`.
- Atualizar a declaração `package` no topo de cada arquivo.
- Atualizar todos os `import` que referenciam o pacote antigo.

## Verification Plan

### Automated Tests
- Executar `gradle assembleDebug` para garantir que o projeto ainda compila.
- Verificar se as referências a `R` e classes internas foram resolvidas corretamente.

### Manual Verification
- Abrir o projeto no Android Studio e verificar se não há erros de lint relacionados a pacotes ou imports.
