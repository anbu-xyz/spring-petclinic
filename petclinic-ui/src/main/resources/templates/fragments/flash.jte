@param String message
@param String error

@if(message != null)
    <div class="alert alert-success" id="success-message">
        <span>${message}</span>
    </div>
@endif
@if(error != null)
    <div class="alert alert-danger" id="error-message">
        <span>${error}</span>
    </div>
@endif
<script>
    setTimeout(function () {
        document.getElementById("success-message")?.style.setProperty("display", "none");
        document.getElementById("error-message")?.style.setProperty("display", "none");
    }, 3000);
</script>
