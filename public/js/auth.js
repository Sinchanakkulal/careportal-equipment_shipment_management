document.addEventListener('DOMContentLoaded',function(){
    var form = field('form');
    if(!form) return;

    if(field('fullname-input')){
        form.addEventListener('submit',handleSignup);
    } else{

        form.addEventListener('submit',handleLogin);

        if(new URLSearchParams(window.location.search).get('registered') === '1'){
            field('success-message').innerText = "Account created.Please log in...";
        }
    }
});

/*---Sign up ---*/
function handleSignup(event){
    event.preventDefault();
    clearErrors();

    var username = field('username-input').value.trim();
    var fullname = field('fullname-input').value.trim();
    var password = field('password-input').value.trim();
    var repeat = field('repeat-password-input').value.trim();

    var errors = getSignupFormErrors(username,fullname,password,repeat);
    if(errors.length > 0){
        showError(errors);
        return;
    }

    var button = event.target.querySelector('button[type="submit"]');
    button.disabled = true;                         // prevent double submit
    button.textContent = 'Creating account...';

    signupUser({ username: username, fullName: fullname, password: password })
      .then(function () {
      window.location.href = 'login.html?registered=1';
      })
        .catch(function (error) {
        showErrors([error.message]);                // e.g. "Username already exists"
        if (/username/i.test(error.message)) markIncorrect('username-input');
        button.disabled = false;
        button.textContent = 'Sign up';
        });
}

/*--login--*/
function handleLogin(event){
    event.preventDefault();
    field('error-message').innerText = "";

    var username = field('username-input').value.trim();
    var password = field('password-input').value;

    var errors = getLoginFormErrors(username, password);
    if(errors.length > 0){
        showError(errors);
        return;
    }

    var button = event.target.querySelector('button[type="submit"]');
    button.disabled = true;
    button.textContent = "Signing in...";

    loginUser({username : username, password : password})
        .then(function(user){
            localStorage.setItem('token', user.token);
            localStorage.setItem('user',JSON.stringify({
                username : user.username,
                fullName : user.fullName,
                
            }));
            window.location.href ='index.html';
        })
        .catch(function(errors){
            showError([errors.message]);
            markIncorrect('username-input');
            markIncorrect('password-input');
            button.disabled = false;
            button.textContent = 'Login';
        });
}

function clearSignupForm() {
  field('form').reset();
  ['username-input', 'fullname-input', 'password-input', 'repeat-password-input'].forEach(function (id) {
    field(id).value = '';
  });
  clearErrors();
}

window.addEventListener('pageshow', function () {
  if (field('fullname-input')) clearSignupForm();     // only on the signup page
});

document.addEventListener('DOMContentLoaded', function () {

    document.querySelectorAll('.pw-eye').forEach(function (eye) {

        var input = eye.parentElement.querySelector('input');
        var svg = eye.querySelector('svg');

        eye.addEventListener('click', function () {

            var hidden = input.type === 'password';

            if(hidden){
                input.type = 'text';
                svg.innerHTML =
                    '<path d="M1 12s4-7 11-7 11 7 11 7-4 7-11 7S1 12 1 12z"/>' +
                    '<circle cx="12" cy="12" r="3"/>';

                eye.setAttribute('aria-label', 'Hide password');
            } else{
                input.type = 'password';
                // Closed eye
                svg.innerHTML =
                    '<path d="M1 12s4-7 11-7 11 7 11 7-4 7-11 7S1 12 1 12z"/>' +
                    '<circle cx="12" cy="12" r="3"/>' +
                    '<line x1="3" y1="3" x2="21" y2="21"/>';

                eye.setAttribute('aria-label', 'Show password');

            }
        });
    });

});