# Configuração de E-mail - AuthService

## Visão Geral

O AuthService agora suporta envio de e-mails via SMTP para o perfil de produção, mantendo o envio via log para desenvolvimento local.

## Perfis de Configuração

### Perfil Local (Desenvolvimento)
- **Perfil ativo**: `local` (padrão)
- **Envio de e-mail**: Via log (LogMailSender)
- **Configuração**: `application.properties`

### Perfil de Produção
- **Perfil ativo**: `prod`
- **Envio de e-mail**: Via SMTP (SmtpMailSender)
- **Configuração**: `application-prod.properties`

## Como Usar

### 1. Desenvolvimento Local (Padrão)
```bash
# O perfil local já está configurado por padrão
mvn spring-boot:run
```

### 2. Produção
```bash
# Ativar perfil de produção
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

## Configuração do MailTrap

Para usar o MailTrap em produção, configure as seguintes variáveis de ambiente:

```bash
export MAILTRAP_USERNAME=seu_username_do_mailtrap
export MAILTRAP_PASSWORD=sua_senha_do_mailtrap
export MAIL_FROM_EMAIL=noreply@seuapp.com
export MAIL_FROM_NAME=Nome da Sua Aplicação
export MAGIC_LINK_BASE_URL=https://seuapp.com/auth/login/magic/verify
export JWT_SECRET=sua_chave_secreta_jwt_para_producao
```

## Endpoints

### Solicitar Magic Link
```http
POST /auth/login/magic
Content-Type: application/json

{
  "email": "usuario@exemplo.com"
}
```

### Verificar Magic Link (POST - mantido para compatibilidade)
```http
POST /auth/login/magic/verify
Content-Type: application/json

{
  "token": "iC08ZeooKK8G6L1BL_sJ-ybGMrk7kEIiEYlBFqpoPvg"
}
```

### Verificar Magic Link (GET - nova funcionalidade)
```http
GET /auth/login/magic/verify?token=iC08ZeooKK8G6L1BL_sJ-ybGMrk7kEIiEYlBFqpoPvg
```

## Estrutura de E-mail

O e-mail enviado contém:
- Assunto: "Link de Acesso - [Nome da Aplicação]"
- Corpo: Link de acesso com data de expiração
- Formato: Texto simples

## Logs

### Desenvolvimento
Os e-mails são logados no console com o formato:
```
[DEV] Magic Link para usuario@exemplo.com: http://localhost:8080/auth/login/magic/verify?token=... (expira em 2024-01-01T12:00:00Z)
```

### Produção
Os e-mails são enviados via SMTP e erros são capturados e relançados como RuntimeException.

## Troubleshooting

### Erro de Conexão SMTP
Verifique se as credenciais do MailTrap estão corretas e se a conta está ativa.

### E-mail não chega
1. Verifique a pasta de spam
2. Confirme se o endereço de e-mail está correto
3. Verifique os logs da aplicação para erros

### Perfil não ativa
Certifique-se de que o perfil correto está sendo usado:
- Local: `spring.profiles.active=local` (padrão)
- Produção: `spring.profiles.active=prod`
