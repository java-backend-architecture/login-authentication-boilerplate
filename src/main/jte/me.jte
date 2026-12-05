@import java.util.List
@import org.springframework.security.web.csrf.CsrfToken

@param String userId
@param List<String> roles
@param List<String> logins
@param CsrfToken csrf
@param String error = null
@param String message = null

<!DOCTYPE html>
<html lang="en" data-bs-theme="light">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Profile</title>
    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body class="bg-body-tertiary">

<main class="d-flex min-vh-100 align-items-center justify-content-center">
    <div class="card shadow-sm" style="width: 26rem;">
        <div class="card-body p-4">
            <h1 class="h4 mb-3 text-center">Profile</h1>

            @if(error != null)
                <div class="alert alert-danger">${error}</div>
            @endif

            @if(message != null)
                <div class="alert alert-success">${message}</div>
            @endif

            <dl>
                <dt>User ID</dt>
                <dd class="text-break">${userId}</dd>

                <dt>Role</dt>
                @for(String role : roles)
                    <dd>${role}</dd>
                @endfor
            </dl>

            <h2 class="h6">Logins</h2>
            <ul class="list-group mb-3">
                @for(String login : logins)
                    <li class="list-group-item d-flex justify-content-between align-items-center">
                        <span class="text-break">${login}</span>
                        @if(logins.size() > 1)
                            <form action="/logins/delete" method="post" class="m-0">
                                <input type="hidden" name="${csrf.getParameterName()}" value="${csrf.getToken()}"/>
                                <input type="hidden" name="login" value="${login}"/>
                                <button class="btn btn-sm btn-outline-danger" type="submit">Remove</button>
                            </form>
                        @endif
                    </li>
                @endfor
            </ul>

            <a class="btn btn-outline-primary w-100" href="/logins/add">Add login</a>

            <a class="btn btn-outline-secondary w-100 mt-2" href="/password">Change password</a>

            <form action="/logout" method="post" class="mt-2">
                <input type="hidden" name="${csrf.getParameterName()}" value="${csrf.getToken()}"/>
                <button class="btn btn-outline-secondary w-100" type="submit">Sign out</button>
            </form>
        </div>
    </div>
</main>

</body>
</html>