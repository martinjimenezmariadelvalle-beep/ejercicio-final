const TIEMPO_LIMITE = 15;
let temporizador = null;
let tiempoRestante = TIEMPO_LIMITE;
let respondiendo = false;

document.addEventListener('DOMContentLoaded', function () {
    iniciarTemporizador();
});

function iniciarTemporizador() {
    tiempoRestante = TIEMPO_LIMITE;
    actualizarTemporizador();
    clearInterval(temporizador);

    temporizador = setInterval(function () {
        tiempoRestante--;
        actualizarTemporizador();

        var timer = document.getElementById('timer');
        if (tiempoRestante <= 5) {
            timer.classList.add('warning');
        }
        if (tiempoRestante <= 3) {
            timer.classList.remove('warning');
            timer.classList.add('danger');
        }

        if (tiempoRestante <= 0) {
            clearInterval(temporizador);
            tiempoAgotado();
        }
    }, 1000);
}

function actualizarTemporizador() {
    var timer = document.getElementById('timer');
    if (!timer) return;
    var span = timer.querySelector('span');
    if (span) span.textContent = tiempoRestante;
    var pct = (tiempoRestante / TIEMPO_LIMITE) * 100;
    timer.style.setProperty('--p', pct + '%');
}

function responder(elemento) {
    if (respondiendo) return;
    respondiendo = true;

    clearInterval(temporizador);

    var opciones = document.querySelectorAll('.quiz-opcion');
    opciones.forEach(function (o) { o.disabled = true; });

    if (elemento) {
        elemento.classList.add('seleccionada');
    }

    var respuesta = elemento ? elemento.getAttribute('data-respuesta') : '';

    var params = new URLSearchParams();
    params.append('respuesta', respuesta);
    params.append('tiempoAgotado', elemento ? 'false' : 'true');

    fetch('/quiz/responder', {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: params.toString()
    })
    .then(function (r) { return r.text(); })
    .then(function (html) {
        mostrarFeedback(html);
    });
}

function tiempoAgotado() {
    responder(null);
}

function mostrarFeedback(html) {
    var contenedor = document.getElementById('feedbackOverlay');
    contenedor.innerHTML = html;
    contenedor.classList.remove('d-none');

    var siguiente = document.querySelector('.feedback-siguiente');
    var url = siguiente ? siguiente.getAttribute('data-url') : '/quiz/resultado';

    setTimeout(function () {
        window.location.href = url;
    }, 1500);
}
