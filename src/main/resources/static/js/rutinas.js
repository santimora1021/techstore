/**
 * Agrega un producto al carrito asumiendo cantidad = 1.
 * @param {HTMLFormElement} formulario - El objeto form que contiene el ID del producto.
 */
function addCart(formulario) {
    // 1. Obtención de datos y ruta
    var idProducto = $(formulario).find('input[name="idProducto"]').val();
    var ruta = $(formulario).attr('action') || '/carrito/agregar';
    
    // 2. Seguridad (CSRF Token)
    var csrfToken = $("meta[name='_csrf']").attr("content");
    var csrfHeader = $("meta[name='_csrf_header']").attr("content");

    // 3. Petición AJAX
    $.ajax({
        url: ruta,
        type: 'POST', 
        data: {
            idProducto: idProducto 
        },
        beforeSend: function(xhr) {
            if (csrfHeader && csrfToken) {
                xhr.setRequestHeader(csrfHeader, csrfToken);
            }
        },
        success: function(response) {
            $("#resultBlock").html(response);
            console.log("Producto agregado al carrito.");
        },
        error: function(xhr, status, error) {
            var mensaje = xhr.responseText || 'Error en la conexión.';
            alert("Error al agregar producto: " + mensaje);
        }
    });
}

/**
 * Muestra una previsualización de la imagen seleccionada y valida su tamaño (Máx 512 Kb).
 * @param {HTMLInputElement} input - El input tipo file.
 */
function mostrarImagen(input) {
    if (input.files && input.files[0]) {
        const imagen = input.files[0];
        const maximo = 512 * 1024; // Límite de 512 Kb
        if (imagen.size <= maximo) {
            var lector = new FileReader();
            lector.onload = function (e) {
                if (typeof $ !== 'undefined' && $('#blah').length) {
                    $('#blah').attr('src', e.target.result).height(200);
                } else {
                    var img = document.getElementById('blah');
                    if (img) {
                        img.src = e.target.result;
                        img.style.height = '200px';
                    }
                }
            };
            lector.readAsDataURL(input.files[0]);
        } else {
            alert("La imagen seleccionada es muy grande... ¡no debe superar los 512 Kb!");
            input.value = ""; // Limpia el input si la imagen es muy grande
        }
    }
}

/**
 * Carga los datos del elemento a eliminar en la ventana modal de confirmación.
 * Incluye comprobación de existencia para evitar errores en vistas sin modal.
 */
document.addEventListener('DOMContentLoaded', function () {
    const confirmModal = document.getElementById('confirmModal');
    if (confirmModal) {
        confirmModal.addEventListener('show.bs.modal', function (event) {
            const button = event.relatedTarget;
            const idInput = document.getElementById('modalId');
            const descSpan = document.getElementById('modalDescripcion');
            
            if (idInput && button) {
                idInput.value = button.getAttribute('data-bs-id');
            }
            if (descSpan && button) {
                descSpan.textContent = button.getAttribute('data-bs-descripcion');
            }
        });
    }
});

/**
 * Alterna (agrega o elimina) un producto en la lista de deseos mediante AJAX.
 * @param {HTMLElement} button - Botón del corazón presionado.
 * @param {number} idProducto - ID del producto a alternar.
 */
function toggleWishlist(button, idProducto) {
    var csrfToken = $("meta[name='_csrf']").attr("content");
    var csrfHeader = $("meta[name='_csrf_header']").attr("content");

    // Pequeño efecto de pulsación visual
    $(button).css('transform', 'scale(1.25)');
    setTimeout(function() {
        $(button).css('transform', 'scale(1)');
    }, 180);

    $.ajax({
        url: '/wishlist/toggle-ajax',
        type: 'POST',
        data: { idProducto: idProducto },
        beforeSend: function(xhr) {
            if (csrfHeader && csrfToken) {
                xhr.setRequestHeader(csrfHeader, csrfToken);
            }
        },
        success: function(response) {
            var icon = $(button).find('i');
            if (response.agregado) {
                icon.removeClass('fa-regular text-muted').addClass('fa-solid fa-heart text-danger');
                $(button).attr('title', 'Eliminar de favoritos');
            } else {
                icon.removeClass('fa-solid text-danger').addClass('fa-regular fa-heart text-muted');
                $(button).attr('title', 'Agregar a favoritos');
            }
            mostrarToastWishlist(response.mensaje);
        },
        error: function(xhr) {
            if (xhr.status === 401 || xhr.status === 403) {
                window.location.href = '/login';
            } else {
                console.error("Error al actualizar la lista de deseos:", xhr);
            }
        }
    });
}

/**
 * Muestra una notificación flotante estilo Toast cuando se modifica la lista de deseos.
 * @param {string} mensaje - Mensaje a mostrar.
 */
function mostrarToastWishlist(mensaje) {
    var toastContainer = document.getElementById('toast-wishlist-container');
    if (!toastContainer) {
        toastContainer = document.createElement('div');
        toastContainer.id = 'toast-wishlist-container';
        toastContainer.className = 'toast-container position-fixed bottom-0 end-0 p-3';
        toastContainer.style.zIndex = '1090';
        document.body.appendChild(toastContainer);
    }
    
    var toastEl = document.createElement('div');
    toastEl.className = 'toast align-items-center text-bg-dark border-0 show shadow';
    toastEl.setAttribute('role', 'alert');
    toastEl.setAttribute('aria-live', 'assertive');
    toastEl.setAttribute('aria-atomic', 'true');
    toastEl.innerHTML = `
        <div class="d-flex">
            <div class="toast-body d-flex align-items-center gap-2">
                <i class="fa-solid fa-heart text-danger"></i> <span>${mensaje}</span>
            </div>
            <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
        </div>
    `;
    toastContainer.appendChild(toastEl);
    setTimeout(function() {
        toastEl.classList.remove('show');
        setTimeout(function() {
            toastEl.remove();
        }, 400);
    }, 3000);
}

/**
 * Oculta automáticamente los mensajes Toast después de 4 segundos.
 */
setTimeout(() => {
    document.querySelectorAll('.toast').forEach(t => t.classList.remove('show'));
}, 4000);