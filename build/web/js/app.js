// Pergunta antes de enviar formulários de exclusão (os que têm data-confirmar).
document.addEventListener('submit', function (evento) {
    var pergunta = evento.target.getAttribute('data-confirmar');
    if (pergunta && !window.confirm(pergunta)) {
        evento.preventDefault();
    }
});
