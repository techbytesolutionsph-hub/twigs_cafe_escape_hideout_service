$(document).on("click", ".hero-button", function (e) {
    e.preventDefault();

    const targetUrl = $(this).attr("href");
    const $button = $(this);

    if ($button.hasClass("loading")) return;

    $button.addClass("loading");
    $("#posLoadingScreen").css("display", "flex");

    requestAnimationFrame(function () {
        $("#posLoadingScreen").addClass("active");
    });

    setTimeout(function () {
        window.location.href = targetUrl;
    }, 4000);
});