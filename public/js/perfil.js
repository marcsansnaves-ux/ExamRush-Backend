const jugador = jugadorActual();

function linea(etiqueta, valor) {
  const termino = document.createElement('dt');
  termino.textContent = etiqueta;
  const detalle = document.createElement('dd');
  detalle.textContent = valor;
  document.querySelector('#datos').append(termino, detalle);
}

async function cargarPerfil() {
  if (!jugador) {
    mostrarMensaje('Inicia sesión para consultar tu perfil.');
    return;
  }
  try {
    const [perfil, inventario, partidas] = await Promise.all([
      llamarApi(`/jugadores/${jugador.id}`),
      llamarApi(`/jugadores/${jugador.id}/inventario`),
      llamarApi(`/jugadores/${jugador.id}/partidas`)
    ]);
    linea('Nombre', perfil.nombre);
    linea('Email', perfil.email);
    linea('Saldo', `${perfil.saldo} puntos`);

    const listaInventario = document.querySelector('#inventario');
    if (!inventario.length) listaInventario.textContent = 'Todavía no tienes objetos.';
    for (const item of inventario) {
      const li = document.createElement('li');
      li.textContent = `${item.nombreObjeto}: ${item.cantidad}`;
      listaInventario.append(li);
    }

    const listaPartidas = document.querySelector('#partidas');
    if (!partidas.length) listaPartidas.textContent = 'Todavía no hay partidas.';
    for (const partida of partidas) {
      const li = document.createElement('li');
      li.textContent = `${partida.puntuacion} puntos · nota ${partida.notaExamen}/10 · ${partida.fecha}`;
      listaPartidas.append(li);
    }
  } catch (error) {
    mostrarMensaje(textoError(error));
  }
}

cargarPerfil();
