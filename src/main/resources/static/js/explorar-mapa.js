
document.addEventListener("DOMContentLoaded", () => {
    const mapElement = document.getElementById("map");

    if (!mapElement || typeof L === "undefined") {
        return;
    }

    const publicaciones = window.publicacionesMapa || [];

    // Vista inicial de Colombia.
    const map = L.map("map").setView([4.5709, -74.2973], 5);

    // Capa cartogrÃ¡fica de OpenStreetMap.
    L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
        maxZoom: 19,
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
    }).addTo(map);


    // GeolocalizaciÃ³n del usuario.
    const botonUbicacion = document.getElementById("btn-ubicacion");
    const estadoUbicacion = document.getElementById("estado-ubicacion");

    let ubicacionUsuario = null;
    let marcadorUsuario = null;


    // Calcula la distancia entre dos coordenadas usando Haversine.
    function calcularDistancia(lat1, lon1, lat2, lon2) {
        const radioTierra = 6371;
        const radianes = grados => grados * Math.PI / 180;

        const diferenciaLatitud = radianes(lat2 - lat1);
        const diferenciaLongitud = radianes(lon2 - lon1);

        const a =
            Math.sin(diferenciaLatitud / 2) ** 2 +
            Math.cos(radianes(lat1)) *
            Math.cos(radianes(lat2)) *
            Math.sin(diferenciaLongitud / 2) ** 2;

        return 2 * radioTierra *
            Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    // Ordena las tarjetas segÃºn su distancia al usuario.
    function ordenarTarjetasPorProximidad(latitudUsuario, longitudUsuario) {
        const lista = document.getElementById("lista-inmuebles");

        if (!lista) return;

        const coordenadasPorId = new Map();

        publicaciones.forEach(publicacion => {
            const lat = Number(publicacion.latitud);
            const lon = Number(publicacion.longitud);

            if (Number.isFinite(lat) && Number.isFinite(lon) &&
                lat >= -90 && lat <= 90 &&
                lon >= -180 && lon <= 180) {

                coordenadasPorId.set(
                    String(publicacion.id),
                    { lat, lon }
                );
            }
        });

        const tarjetas = Array.from(
            lista.querySelectorAll(":scope > a[data-publicacion-id]")
        );

        const tarjetasOrdenadas = tarjetas.map(tarjeta => {
            const id = tarjeta.dataset.publicacionId;
            const coordenadas = coordenadasPorId.get(id);

            const distancia = coordenadas
                ? calcularDistancia(
                    latitudUsuario,
                    longitudUsuario,
                    coordenadas.lat,
                    coordenadas.lon
                )
                : Infinity;

            return { tarjeta, distancia };
        });

        tarjetasOrdenadas.sort((a, b) => a.distancia - b.distancia);

        tarjetasOrdenadas.forEach(({ tarjeta, distancia }) => {
            lista.appendChild(tarjeta);

            const contenido = tarjeta.querySelector("article .p-space-md");
            if (!contenido) return;

            let etiqueta = contenido.querySelector("[data-distancia]");

            if (!etiqueta) {
                etiqueta = document.createElement("p");
                etiqueta.dataset.distancia = "true";
                etiqueta.className = "text-sm font-medium text-primary";
                contenido.appendChild(etiqueta);
            }

            etiqueta.textContent = Number.isFinite(distancia)
                ? `A ${distancia.toFixed(1)} km de ti`
                : "Distancia no disponible";
        });
    }


    if (botonUbicacion && estadoUbicacion) {
        botonUbicacion.addEventListener("click", () => {
            if (!navigator.geolocation) {
                estadoUbicacion.textContent =
                    "Tu navegador no soporta la geolocalizaciÃ³n.";
                return;
            }

            botonUbicacion.disabled = true;
            estadoUbicacion.textContent = "Obteniendo tu ubicaciÃ³n...";

            navigator.geolocation.getCurrentPosition(
                (posicion) => {
                    const latitud = posicion.coords.latitude;
                    const longitud = posicion.coords.longitude;

                    ubicacionUsuario = { latitud, longitud };

                    if (marcadorUsuario) {
                        map.removeLayer(marcadorUsuario);
                    }

                    marcadorUsuario = L.circleMarker(
                        [latitud, longitud],
                        {
                            radius: 9,
                            color: "#ffffff",
                            weight: 3,
                            fillColor: "#2563eb",
                            fillOpacity: 1
                        }
                    ).addTo(map);

                    marcadorUsuario.bindPopup("Tu ubicaciÃ³n");

                    map.setView([latitud, longitud], 13);

                    ordenarTarjetasPorProximidad(latitud, longitud);

                    estadoUbicacion.textContent =
                        "Tu ubicaciÃ³n se ha encontrado correctamente.";

                    botonUbicacion.disabled = false;
                },
                (error) => {
                    const mensajes = {
                        1: "No concediste permiso para acceder a tu ubicaciÃ³n.",
                        2: "No fue posible determinar tu ubicaciÃ³n.",
                        3: "La solicitud de ubicaciÃ³n agotÃ³ el tiempo de espera."
                    };

                    estadoUbicacion.textContent =
                        mensajes[error.code] || "OcurriÃ³ un error al obtener tu ubicaciÃ³n.";

                    botonUbicacion.disabled = false;
                },
                {
                    enableHighAccuracy: false,
                    timeout: 10000,
                    maximumAge: 60000
                }
            );
        });
    }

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

    // Corregimos el tamaÃ±o del mapa despuÃ©s de su renderizado.
    setTimeout(() => map.invalidateSize(), 100);
});
