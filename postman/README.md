# Netflix SSO - Postman Collection

Esta pasta contém a collection do Postman com todos os endpoints da API Netflix SSO, juntamente com os ambientes para diferentes estágios de desenvolvimento.

## 📁 Arquivos

| Arquivo | Descrição |
|---------|-----------|
| `Netflix-SSO-API.postman_collection.json` | Collection principal com todos os endpoints |
| `Netflix-SSO-DEV.postman_environment.json` | Ambiente de desenvolvimento local |
| `Netflix-SSO-Homologacao.postman_environment.json` | Ambiente de homologação/staging |
| `Netflix-SSO-Producao.postman_environment.json` | Ambiente de produção |

## 🚀 Como Importar

### Via Interface do Postman:

1. Abra o Postman
2. Clique em **Import** (canto superior esquerdo)
3. Arraste todos os arquivos `.json` desta pasta ou clique em **Upload Files**
4. Clique em **Import**

### Via Linha de Comando (Newman):

```bash
# Instalar Newman globalmente
npm install -g newman

# Executar a collection com ambiente DEV
newman run Netflix-SSO-API.postman_collection.json -e Netflix-SSO-DEV.postman_environment.json
```

## 🔧 Configuração dos Ambientes

### DEV (Local)
- **URL Base**: `http://localhost:9004`
- Usado para desenvolvimento local
- O servidor deve estar rodando localmente

### Homologação (Staging)
- **URL Base**: `https://sso-staging.netflix.internal`
- **⚠️ Ajuste a URL** conforme seu ambiente de homologação real

### Produção
- **URL Base**: `https://sso.netflix.com`
- **⚠️ Ajuste a URL** conforme seu ambiente de produção real

## 📋 Endpoints Disponíveis

### Auth - Endpoints Públicos (`/api/auth`)

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `GET` | `/checkEmailInUse` | Verifica se email está em uso |
| `GET` | `/checkUsernameInUse` | Verifica se username está em uso |
| `POST` | `/register` | Registrar novo usuário |
| `POST` | `/login` | Autenticar usuário |
| `GET` | `/registrationConfirmation` | Confirmar registro via email |
| `GET` | `/resendRegistrationToken` | Reenviar token de verificação |
| `POST` | `/password/resetlink` | Solicitar link de reset de senha |
| `POST` | `/password/reset` | Resetar senha |
| `POST` | `/refresh` | Renovar token JWT |

### User - Endpoints Autenticados (`/api/user`)

| Método | Endpoint | Descrição | Role Necessária |
|--------|----------|-----------|-----------------|
| `GET` | `/me` | Obter perfil do usuário | `USER` |
| `GET` | `/admins` | Listar admins | `ADMIN` |
| `POST` | `/password/update` | Atualizar senha | `USER` |
| `POST` | `/logout` | Logout do sistema | - |

### Documentação

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `GET` | `/swagger-ui` | Interface Swagger UI |
| `GET` | `/v3/api-docs` | Especificação OpenAPI JSON |

## 🔐 Autenticação

### Fluxo de Autenticação:

```mermaid
sequenceDiagram
    participant U as Usuário
    participant A as API
    
    U->>A: POST /api/auth/register
    A->>U: Email de verificação
    U->>A: GET /api/auth/registrationConfirmation?token=xxx
    A->>U: Usuário verificado
    U->>A: POST /api/auth/login
    A->>U: accessToken + refreshToken
    U->>A: GET /api/user/me (com Bearer token)
    A->>U: Dados do usuário
    U->>A: POST /api/auth/refresh (quando token expira)
    A->>U: Novo accessToken
    U->>A: POST /api/user/logout
    A->>U: Logout confirmado
```

### Scripts Automáticos:

A collection inclui scripts que automaticamente:

1. **No Login**: Salva `accessToken` e `refreshToken` nas variáveis
2. **No Refresh**: Atualiza o `accessToken` automaticamente
3. **No Logout**: Limpa os tokens salvos

### Autenticação Manual:

Se preferir configurar manualmente:

1. Faça login usando o endpoint `/api/auth/login`
2. Copie o `accessToken` da resposta
3. Para requisições autenticadas, adicione o header:
   ```
   Authorization: Bearer {seu_access_token}
   ```

## 📱 Tipos de Dispositivo

Ao fazer login ou logout, use um dos seguintes tipos de dispositivo:

- `DEVICE_TYPE_ANDROID` - Dispositivo Android
- `DEVICE_TYPE_IOS` - Dispositivo iOS

## 🧪 Exemplo de Uso

### 1. Registrar Usuário:
```json
POST /api/auth/register
{
    "email": "usuario@exemplo.com",
    "password": "SenhaSegura123!",
    "username": "meuusuario",
    "registerAsAdmin": false
}
```

### 2. Fazer Login:
```json
POST /api/auth/login
{
    "email": "usuario@exemplo.com",
    "password": "SenhaSegura123!",
    "deviceInfo": {
        "deviceId": "meu-device-id",
        "deviceType": "DEVICE_TYPE_ANDROID",
        "notificationToken": "fcm-token-opcional"
    }
}
```

### 3. Acessar Perfil (Autenticado):
```
GET /api/user/me
Authorization: Bearer eyJhbGciOiJIUzUxMiJ9...
```

## ⚙️ Variáveis de Ambiente

| Variável | Descrição |
|----------|-----------|
| `BASE_URL` | URL base da API |
| `accessToken` | Token JWT de acesso (preenchido automaticamente no login) |
| `refreshToken` | Token de refresh (preenchido automaticamente no login) |
| `testUserEmail` | Email do usuário de teste |
| `testUserPassword` | Senha do usuário de teste |
| `testDeviceId` | ID do dispositivo de teste |

## 🔄 Atualizando as URLs dos Ambientes

Antes de usar, atualize as URLs nos arquivos de ambiente:

1. **Homologação**: Edite `Netflix-SSO-Homologacao.postman_environment.json`
   - Altere `BASE_URL` para sua URL de staging real

2. **Produção**: Edite `Netflix-SSO-Producao.postman_environment.json`
   - Altere `BASE_URL` para sua URL de produção real

## 📞 Suporte

Para dúvidas sobre a API, consulte:
- Documentação Swagger: `{BASE_URL}/swagger-ui`
- Especificação OpenAPI: `{BASE_URL}/v3/api-docs`
