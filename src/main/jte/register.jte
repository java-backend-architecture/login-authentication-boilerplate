@import dev.dmitriirussu.securitybase.application.form.RegistrationForm
@import org.springframework.security.web.csrf.CsrfToken

@param RegistrationForm form
@param CsrfToken csrf
@param String error = null

<!DOCTYPE html>
<html lang="en" data-bs-theme="light">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Sign up</title>
    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body class="bg-body-tertiary">

<main class="d-flex min-vh-100 align-items-center justify-content-center">
    <div class="card shadow-sm" style="width: 22rem;">
        <div class="card-body p-4">
            <h1 class="h4 mb-3 text-center">Sign up</h1>

            @if(error != null)
                <div class="alert alert-danger">${error}</div>
            @endif

            <form action="/register" method="post">
                <input type="hidden" name="${csrf.getParameterName()}" value="${csrf.getToken()}"/>

                <div class="mb-3">
                    <label class="form-label" for="email">Email</label>
                    <input class="form-control" id="email" type="email" name="email"
                           autocomplete="email" maxlength="50" required value="${form.email()}"/>
                </div>
                <div class="mb-3">
                    <label class="form-label" for="password">Password</label>
                    <input class="form-control" id="password" type="password" name="password"
                           autocomplete="new-password" minlength="8" maxlength="72" required/>
                </div>
                <div class="mb-3">
                    <label class="form-label" for="confirmPassword">Repeat password</label>
                    <input class="form-control" id="confirmPassword" type="password" name="confirmPassword"
                           autocomplete="new-password" required/>
                </div>
                <button class="btn btn-primary w-100" type="submit">Sign up</button>
            </form>

            <a class="btn btn-link w-100 mt-2" href="/login">Already have an account? Sign in</a>
        </div>
    </div>
</main>

</body>
</html>