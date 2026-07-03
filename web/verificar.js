const SEGUNDOS_ESPERA = 70;
let restante;
const btnReenviar = document.getElementById('btnReenviar');
const mensajeReenvio = document.getElementById('mensajeReenvio');

function iniciarContador()
{
    restante = SEGUNDOS_ESPERA;
    btnReenviar.disabled = true;
    btnReenviar.textContent = 'Reenviar código (' + restante + 's)';
    const intervalo = setInterval(function ()
    {
        restante--;
        if (restante <= 0)
        {
            clearInterval(intervalo);
            btnReenviar.disabled = false;
            btnReenviar.textContent = 'Reenviar código';
        }
        else
        {
            btnReenviar.textContent = 'Reenviar código (' + restante + 's)';
        }
    }, 1000);
}

btnReenviar.addEventListener('click', function ()
{
    const correo = document.getElementById('tfCorreo').value;
    if (!correo)
    {
        mensajeReenvio.textContent = 'Escribe tu correo primero.';
        return;
    }
    btnReenviar.disabled = true;
    mensajeReenvio.textContent = 'Enviando...';
    const params = new URLSearchParams();
    params.append('accion', 'Reenviar');
    params.append('tfCorreo', correo);
    fetch('SVerificar', {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: params
    })
    .then(function (resp)
    {
        return resp.text();
    })
    .then(function (texto)
    {
        if (texto.trim() === 'OK')
        {
            mensajeReenvio.textContent = 'Código reenviado. Revisa tu correo.';
        }
        else
        {
            mensajeReenvio.textContent = 'No se pudo reenviar. Vuelve a registrarte.';
        }
        iniciarContador();
    })
    .catch(function ()
    {
        mensajeReenvio.textContent = 'Error de conexión. Intenta de nuevo.';
        btnReenviar.disabled = false;
    });
});

const mensajeError = document.querySelector('.mensaje-error');
if (mensajeError && mensajeError.textContent.toLowerCase().includes('expiró'))
{
    btnReenviar.disabled = false;
    btnReenviar.textContent = 'Reenviar código';
}
else
{
    iniciarContador();
}