# Arquitetura do Projeto - DDD + Clean Architecture

## Visão Geral

Este projeto segue os princípios de **Domain-Driven Design (DDD)** combinados com **Clean Architecture** para garantir uma estrutura de código maintível, testável e escalável.

## Estrutura de Pacotes

```
com.microservices.netflix.auth.sso/
├── application/                    # Camada de Aplicação
│   ├── dto/                        # Data Transfer Objects
│   │   ├── request/                # DTOs de entrada (requests)
│   │   └── response/               # DTOs de saída (responses)
│   ├── port/                       # Portas (interfaces)
│   │   ├── in/                     # Portas de entrada (Use Cases)
│   │   └── out/                    # Portas de saída (para infraestrutura)
│   └── service/                    # Serviços de Aplicação
│
├── domain/                         # Camada de Domínio (núcleo)
│   ├── event/                      # Eventos de Domínio
│   │   └── listener/               # Listeners de eventos
│   ├── exception/                  # Exceções de Domínio
│   │   ├── auth/                   # Exceções de autenticação
│   │   ├── base/                   # Exceções base
│   │   ├── mail/                   # Exceções de email
│   │   ├── resource/               # Exceções de recursos
│   │   └── token/                  # Exceções de tokens
│   ├── model/                      # Entidades, Value Objects, Aggregates
│   │   ├── audit/                  # Classes de auditoria (DateAudit)
│   │   ├── device/                 # Dispositivos (DeviceType, UserDevice)
│   │   ├── mail/                   # Email (Mail)
│   │   ├── token/                  # Tokens (EmailVerification, Refresh, PasswordReset)
│   │   └── user/                   # Usuário (User, Role, RoleName, CustomUserDetails)
│   ├── repository/                 # Interfaces de Repositório (contratos)
│   └── service/                    # Serviços de Domínio
│       ├── device/                 # Serviços de dispositivo
│       │   ├── port/               # Interfaces
│       │   └── impl/               # Implementações
│       ├── mail/                   # Serviços de email
│       ├── token/                  # Serviços de token
│       │   ├── port/               # Interfaces
│       │   └── impl/               # Implementações
│       └── user/                   # Serviços de usuário
│           ├── port/               # Interfaces
│           └── impl/               # Implementações
│
├── infrastructure/                 # Camada de Infraestrutura
│   ├── adapter/                    # Adaptadores de portas
│   ├── cache/                      # Implementações de cache (LoggedOutJwtTokenCache)
│   ├── config/                     # Configurações Spring (Audit, JPA, Mail, Swagger, Security)
│   ├── http/                       # Camada HTTP
│   │   ├── advice/                 # Exception Handlers globais
│   │   ├── annotation/             # Anotações customizadas (@CurrentUser)
│   │   ├── controller/             # Controllers REST
│   │   └── mapper/                 # Mapeadores DTO <-> Domain
│   ├── repository/                 # Repositórios JPA
│   ├── security/                   # Componentes de segurança (JWT, Filters, Adapters)
│   └── validation/                 # Validadores customizados
│       ├── annotation/             # Anotações (@MatchPassword, @NullOrNotBlank)
│       └── validator/              # Implementações de validadores
│
└── util/                           # Utilitários
```

## Camadas e Responsabilidades

### 1. Domain Layer (Domínio)
A camada mais interna, contém a lógica de negócio pura:
- **Entities**: Objetos com identidade (User, Role, etc.)
- **Value Objects**: Objetos imutáveis sem identidade
- **Aggregates**: Clusters de entidades tratadas como unidade
- **Domain Services**: Lógica que não pertence a uma entidade específica
- **Domain Events**: Eventos que representam acontecimentos do domínio
- **Repository Interfaces**: Contratos para persistência

### 2. Application Layer (Aplicação)
Orquestra os casos de uso:
- **Use Cases (Ports In)**: Interfaces definindo as operações disponíveis
- **Application Services**: Implementações dos casos de uso
- **DTOs**: Objetos para transferência de dados entre camadas
- **Ports Out**: Interfaces para serviços externos

### 3. Infrastructure Layer (Infraestrutura)
Implementações concretas:
- **Adapters**: Implementações das portas de saída
- **Persistence**: Repositórios JPA
- **Security**: JWT, filtros, autenticação
- **Config**: Configurações Spring

### 4. Interfaces Layer (Interface)
Ponto de entrada da aplicação:
- **Controllers**: Endpoints REST
- **Mappers**: Conversão DTO <-> Domain
- **Exception Handlers**: Tratamento global de exceções

## Fluxo de Dependências

```
interfaces → application → domain ← infrastructure
                ↑                        ↓
                └────────────────────────┘
```

- **domain** não depende de nenhuma outra camada
- **application** depende apenas de domain
- **infrastructure** depende de application e domain
- **interfaces** depende de application

## Princípios Seguidos

1. **Dependency Inversion**: Camadas internas definem interfaces, externas implementam
2. **Single Responsibility**: Cada classe tem uma única responsabilidade
3. **Open/Closed**: Aberto para extensão, fechado para modificação
4. **Interface Segregation**: Interfaces específicas para cada cliente
5. **Liskov Substitution**: Subtipos devem ser substituíveis por seus tipos base

## Exemplos de Uso

### Criando um novo Use Case

```java
// 1. Definir a porta de entrada (application/port/in)
public interface MyUseCase {
    Result execute(Request request);
}

// 2. Implementar o serviço de aplicação (application/service)
@Service
public class MyAppService implements MyUseCase {
    @Override
    public Result execute(Request request) {
        // Orquestrar serviços de domínio
    }
}

// 3. Usar no controller (interfaces/rest/controller)
@RestController
public class MyController {
    private final MyUseCase useCase;
    
    @PostMapping("/api/my-endpoint")
    public ResponseEntity<Response> handle(@RequestBody Request request) {
        return ResponseEntity.ok(useCase.execute(request));
    }
}
```

### Adicionando uma nova Entidade

```java
// 1. Criar a entidade no domínio (domain/model)
@Entity
public class MyEntity extends DateAudit {
    // campos e comportamentos
}

// 2. Criar interface do repositório (domain/repository)
public interface IMyEntityRepository {
    Optional<MyEntity> findById(Long id);
    MyEntity save(MyEntity entity);
}

// 3. Implementar repositório JPA (infrastructure/persistence)
@Repository
public interface MyEntityJpaRepository extends JpaRepository<MyEntity, Long> {
}

// 4. Criar adapter (infrastructure/adapter)
@Component
public class MyEntityRepositoryAdapter implements IMyEntityRepository {
    private final MyEntityJpaRepository jpaRepository;
    // implementação
}
```

## Testes

- **Unit Tests**: Testar domain e application isoladamente
- **Integration Tests**: Testar infrastructure com banco de dados
- **E2E Tests**: Testar interfaces/controllers
