async function cargarRanking() {
  try {
    const ranking = await llamarApi('/ranking?limite=10');
    const lista = document.querySelector('#resultados');
    lista.replaceChildren();
    for (const fila of ranking) {
      const li = document.createElement('li');
      li.textContent = `${fila.nombre}: ${fila.puntuacion} puntos`;
      lista.append(li);
    }
    mostrarMensaje(ranking.length ? '' : 'Aún no hay partidas guardadas.');
  } catch (error) {
    mostrarMensaje(textoError(error));
  }
}

document.querySelector('#cargar').addEventListener('click', cargarRanking);
cargarRanking();
