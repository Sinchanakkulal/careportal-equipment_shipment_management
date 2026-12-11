document.addEventListener("DOMContentLoaded",function(){
    var btn = document.getElementById("profileBtn");
    var menu = document.getElementById("profileMenu");
    var nameEl = document.getElementById("profileName");
    var userEl = document.getElementById("profileUser");
    var logoutBtn = document.getElementById("logoutBtn");

    var user = null;

    try {
        user = JSON.parse(localStorage.getItem('user'));
    } catch (e) {}

        // No saved user or saved information has expired
    if (!user) {
        localStorage.removeItem('user');
        window.location.href = 'login.html';
        return;
    }

    btn.textContent = (user.fullName || user.username)
        .charAt(0)
        .toUpperCase();

    nameEl.textContent = user.fullName;
    userEl.textContent = '@' + user.username;

    // Button click → open/close
    btn.addEventListener("click", function(e) {
        e.stopPropagation();
        menu.hidden = !menu.hidden;
    });

    // Click inside menu → don't close
    menu.addEventListener("click", function(e) {
        e.stopPropagation();
    });

    // Click outside → close
    document.addEventListener("click", function() {
        menu.hidden = true;
    });
    
    logoutBtn.addEventListener('click',function(){
        logoutUser().finally( function(){
            localStorage.removeItem('token');
            localStorage.removeItem('user');
            window.location.href = "login.html";
        });
    });
});