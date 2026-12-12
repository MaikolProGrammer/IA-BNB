
document.addEventListener("DOMContentLoaded", () => {
    const mapElement = document.getElementById("map");

    if (!mapElement || typeof L === "undefined") {
        return;
    }

    const publicaciones = window.publicacionesMapa || [];

    // Vista inicial de Colombia.
    const map = L.map("map").setView([4.5709, -74.2973], 5);

    // Capa cartográfica de OpenStreetMap.
    L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
        maxZoom: 19,
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
    }).addTo(map);

    const marcadores = [];

    publicaciones.forEach((publicacion) => {
        const latitud = Number(publicacion.latitud);
        const longitud = Number(publicacion.longitud);

        if (!Number.isFinite(latitud) || !Number.isFinite(longitud)) {
            return;
        }

        if (latitud < -90 || latitud > 90 ||
            longitud < -180 || longitud > 180) {
            return;
        }

        const marcador = L.marker([latitud, longitud]).addTo(map);

        // Construimos el contenido sin insertar HTML del usuario.
        const popup = document.createElement("div");

        const titulo = document.createElement("strong");
        titulo.textContent = publicacion.titulo || "Alojamiento";
        popup.appendChild(titulo);

        const precio = document.createElement("p");
        const valor = Number(publicacion.precioPorNoche);
        precio.textContent = Number.isFinite(valor)
            ? `${publicacion.moneda || ""} ${new Intl.NumberFormat("es-CO").format(valor)} / noche`
            : "Precio no disponible";
        popup.appendChild(precio);

        const municipio = document.createElement("p");
        municipio.textContent = publicacion.municipio || "";
        popup.appendChild(municipio);

        const enlace = document.createElement("a");
        enlace.href = `/publicaciones/${encodeURIComponent(publicacion.id)}`;
        enlace.textContent = "Ver alojamiento";
        popup.appendChild(enlace);

        marcador.bindPopup(popup);
        marcadores.push(marcador);
    });

    // Ajustamos el mapa para mostrar todos los alojamientos.
    if (marcadores.length > 0) {
        const grupo = L.featureGroup(marcadores);
        map.fitBounds(grupo.getBounds(), { padding: [30, 30] });
    }

    // Corregimos el tamaño del mapa después de su renderizado.
    setTimeout(() => map.invalidateSize(), 100);
});
