document.querySelector('#registro').addEventListener('submit', async (event) => {
  event.preventDefault();
  const formulario = event.target;
  const datos = Object.fromEntries(new FormData(formulario));
  if (datos.password !== datos.password2) {
    mostrarMensaje('Las contraseñas no coinciden.');
    return;
  }
  try {
    const jugador = await enviarJson('/usuarios/registro', datos);
    mostrarMensaje(`Cuenta creada para ${jugador.nombre}. Ya puedes iniciar sesión.`);
    formulario.reset();
  } catch (error) {
    mostrarMensaje(textoError(error));
  }
});
