@import org.springframework.security.web.csrf.CsrfToken

@param CsrfToken csrf
@param String error = null

<!DOCTYPE html>
<html lang="en" data-bs-theme="light">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Change password</title>
    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head>
<body class="bg-body-tertiary">

<main class="d-flex min-vh-100 align-items-center justify-content-center">
    <div class="card shadow-sm" style="width: 22rem;">
        <div class="card-body p-4">
            <h1 class="h4 mb-3 text-center">Change password</h1>

            @if(error != null)
                <div class="alert alert-danger">${error}</div>
            @endif

            <form action="/password" method="post">
                <input type="hidden" name="${csrf.getParameterName()}" value="${csrf.getToken()}"/>

                <div class="mb-3">
                    <label class="form-label" for="oldPassword">Current password</label>
                    <input class="form-control" id="oldPassword" type="password" name="oldPassword"
                           autocomplete="current-password" required autofocus/>
                </div>
                <div class="mb-3">
                    <label class="form-label" for="newPassword">New password</label>
                    <input class="form-control" id="newPassword" type="password" name="newPassword"
                           autocomplete="new-password" minlength="8" maxlength="72" required/>
                </div>
                <div class="mb-3">
                    <label class="form-label" for="confirmPassword">Repeat new password</label>
                    <input class="form-control" id="confirmPassword" type="password" name="confirmPassword"
                           autocomplete="new-password" required/>
                </div>
                <button class="btn btn-primary w-100" type="submit">Change</button>
            </form>

            <a class="btn btn-link w-100 mt-2" href="/">Back</a>
        </div>
    </div>
</main>

</body>
</html>