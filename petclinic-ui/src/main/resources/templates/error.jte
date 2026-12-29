@import uk.anbu.spring.sample.petclinic.ui.Messages

@param Integer status = null
@param String message = null

@template.fragments.layout(activeMenu = "error", content = @`
    <img src="/resources/images/pets.png" alt="Pets"/>
    <h2>${Messages.get("somethingHappened")}</h2>
    <p>${Messages.get(status != null && status == 404 ? "error.404" : status != null && status == 500 ? "error.500" : "error.general")}</p>
    @if(message != null)
        <p>${message}</p>
    @endif
`)
