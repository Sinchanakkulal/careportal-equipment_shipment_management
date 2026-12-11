
function field(id) {
  return document.getElementById(id);
}

function markIncorrect(id) {
  var input = field(id);
  if (input) input.parentElement.classList.add('incorrect');
}


function clearErrors(){
  document.querySelectorAll('.incorrect').forEach(function(el){
    el.classList.remove('incorrect');
  });
  field('error-message').innerText = '';
}


function showError(errors){
  field('error-message').innerText = errors.join('. ');
}


function getSignupFormErrors(username, fullname, password, repeatPassword){
  let errors = [];

  if(username === '' || username == null){
    errors.push('username is required');
    markIncorrect('username-input');
  } else if (username.length < 3 || username.length > 50 || !/^[A-Za-z0-9_.-]+$/.test(username)) {
    errors.push('Username must be 3 to 50 characters: letters, digits, _ . or -');
    markIncorrect('username-input');
  }

  if(fullname === '' || fullname == null){
    errors.push('fullname is required');
    markIncorrect('fullname-input');
  }else if (fullname.length > 100) {
    errors.push('Full name must be 100 characters or less');
    markIncorrect('fullname-input');
  }


  if(password === '' || password == null){
    errors.push('Password is required');
     markIncorrect('password-input');
  }else if (password.length < 8 || password.length > 72 || !/[A-Za-z]/.test(password) || !/[0-9]/.test(password)) {
    errors.push('Password must be 8 to 72 characters with a letter and a digit');
    markIncorrect('password-input');
  }


  if(password !== repeatPassword){
    errors.push('Password does not match repeated password');
    markIncorrect('repeat-password-input');
  }

  return errors;
}

function getLoginFormErrors(username, password){
  let errors = [];

  if(username === '' || username == null){
    errors.push('username is required');
    markIncorrect('username-input');
  }
  if(password === '' || password == null){
    errors.push('Password is required');
    markIncorrect('password-input');
  }

  return errors;
}


/* typing in a field removes its red mark and the message */
document.addEventListener('DOMContentLoaded', function () {
  document.querySelectorAll('input').forEach(function (input) {
    input.addEventListener('input', function () {
      if (input.parentElement.classList.contains('incorrect')) {
        input.parentElement.classList.remove('incorrect');
        field('error-message').innerText = '';
      }
    });
  });
});
