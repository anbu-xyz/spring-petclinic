@import uk.anbu.spring.sample.petclinic.ui.Messages

@template.fragments.layout(activeMenu = "home", content = @`
    <h2>${Messages.get("welcome")}</h2>
    <div class="row">
        <div class="col-md-12">
            <img class="img-responsive" src="/resources/images/pets.png" alt="Pets"/>
        </div>
    </div>
`)
