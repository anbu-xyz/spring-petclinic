@import uk.anbu.spring.sample.petclinic.dto.OwnerDto
@import uk.anbu.spring.sample.petclinic.dto.PetDto
@import uk.anbu.spring.sample.petclinic.dto.VisitDto
@import uk.anbu.spring.sample.petclinic.ui.Messages
@import java.util.Locale

@param OwnerDto owner
@param String message = null
@param String error = null

@template.fragments.layout(activeMenu = "owners", content = @`
    <h2>${Messages.get("ownerInformation")}</h2>
    @template.fragments.flash(message = message, error = error)

    <table class="table table-striped">
        <tr>
            <th>${Messages.get("name")}</th>
            <td><b>${owner.getFirstName() + " " + owner.getLastName()}</b></td>
        </tr>
        <tr>
            <th>${Messages.get("address")}</th>
            <td>${owner.getAddress()}</td>
        </tr>
        <tr>
            <th>${Messages.get("city")}</th>
            <td>${owner.getCity()}</td>
        </tr>
        <tr>
            <th>${Messages.get("telephone")}</th>
            <td>${owner.getTelephone()}</td>
        </tr>
    </table>

    <a href="/owners/${owner.getEid()}/edit" class="btn btn-primary">${Messages.get("editOwner")}</a>
    <a href="/owners/${owner.getEid()}/pets/new" class="btn btn-primary">${Messages.get("addNewPet")}</a>

    <br />
    <br />
    <br />
    <h2>${Messages.get("petsAndVisits")}</h2>

    <table class="table table-striped">
        @for(PetDto pet : owner.getPets())
            <tr>
                <td valign="top">
                    <dl class="dl-horizontal">
                        <dt>${Messages.get("name")}</dt>
                        <dd>${pet.getName()}</dd>
                        <dt>${Messages.get("birthDate")}</dt>
                        <dd>${pet.getBirthDate().toString()}</dd>
                        <dt>${Messages.get("type")}</dt>
                        <dd>${pet.getType().code().toLowerCase(Locale.ROOT)}</dd>
                    </dl>
                </td>
                <td valign="top">
                    <table class="table-condensed">
                        <thead>
                        <tr>
                            <th>${Messages.get("visitDate")}</th>
                            <th>${Messages.get("description")}</th>
                        </tr>
                        </thead>
                        @for(VisitDto visit : pet.getVisits())
                            <tr>
                                <td>${visit.getVisitDate().toString()}</td>
                                <td>${visit.getDescription()}</td>
                            </tr>
                        @endfor
                        <tr>
                            <td><a href="/owners/${owner.getEid()}/pets/${pet.getEid()}/edit">${Messages.get("editPet")}</a></td>
                            <td><a href="/owners/${owner.getEid()}/pets/${pet.getEid()}/visits/new">${Messages.get("addVisit")}</a></td>
                        </tr>
                    </table>
                </td>
            </tr>
        @endfor
    </table>
`)
