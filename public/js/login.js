document.querySelector('#login').addEventListener('submit', async (event) => {
  event.preventDefault();
  const datos = Object.fromEntries(new FormData(event.target));
  try {
    const jugador = await enviarJson('/usuarios/login', datos);
    guardarJugador(jugador);
    location.href = 'tienda.html';
  } catch (error) {
    mostrarMensaje(textoError(error));
  }
});
