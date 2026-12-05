@import org.springframework.security.web.csrf.CsrfToken

@param CsrfToken csrf
@param String error = null
@param boolean logout = false

<!DOCTYPE html>
<html lang="en" data-bs-theme="light">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Sign in</title>
    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body class="bg-body-tertiary">

<main class="d-flex min-vh-100 align-items-center justify-content-center">
    <div class="card shadow-sm" style="width: 22rem;">
        <div class="card-body p-4">
            <h1 class="h4 mb-3 text-center">Sign in</h1>

            @if(error != null)
                <div class="alert alert-danger">${error}</div>
            @endif
            @if(logout)
                <div class="alert alert-success">You have been signed out</div>
            @endif

            <form action="/login" method="post">
                <input type="hidden" name="${csrf.getParameterName()}" value="${csrf.getToken()}"/>

                <div class="mb-3">
                    <label class="form-label" for="username">Email</label>
                    <input class="form-control" id="username" type="email" name="username"
                           autocomplete="username" required autofocus/>
                </div>
                <div class="mb-3">
                    <label class="form-label" for="password">Password</label>
                    <input class="form-control" id="password" type="password" name="password"
                           autocomplete="current-password" required/>
                </div>
                <button class="btn btn-primary w-100" type="submit">Sign in</button>
            </form>

            <a class="btn btn-link w-100 mt-2" href="/register">No account? Sign up</a>
        </div>
    </div>
</main>

</body>
</html>