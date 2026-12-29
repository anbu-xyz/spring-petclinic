@import uk.anbu.spring.sample.petclinic.dto.OwnerDto
@import uk.anbu.spring.sample.petclinic.dto.PetDto
@import uk.anbu.spring.sample.petclinic.dto.VisitDto
@import uk.anbu.spring.sample.petclinic.ui.Messages
@import org.springframework.validation.BindingResult
@import java.time.LocalDate
@import java.util.Locale

@param VisitDto visit
@param PetDto pet
@param OwnerDto owner
@param LocalDate minVisitDate
@param BindingResult bindingResult = null

@template.fragments.layout(activeMenu = "owners", content = @`
    <h2>${Messages.get("new")} Visit</h2>

    <b>${Messages.get("pet")}</b>
    <table class="table table-striped">
        <thead>
        <tr>
            <th>${Messages.get("name")}</th>
            <th>${Messages.get("birthDate")}</th>
            <th>${Messages.get("type")}</th>
            <th>${Messages.get("owner")}</th>
        </tr>
        </thead>
        <tr>
            <td>${pet.getName()}</td>
            <td>${pet.getBirthDate().toString()}</td>
            <td>${pet.getType().code().toLowerCase(Locale.ROOT)}</td>
            <td>${owner.getFirstName() + " " + owner.getLastName()}</td>
        </tr>
    </table>

    <form class="form-horizontal" method="post">
        <div class="form-group has-feedback">
            @template.fragments.inputField(label = Messages.get("date"), name = "visitDate", type = "date", value = visit.getVisitDate() == null ? null : visit.getVisitDate().toString(), bindingResult = bindingResult, min = minVisitDate.toString())
            @template.fragments.inputField(label = Messages.get("description"), name = "description", type = "text", value = visit.getDescription(), bindingResult = bindingResult)
        </div>
        <div class="form-group">
            <div class="col-sm-offset-2 col-sm-10">
                <button class="btn btn-primary" type="submit">${Messages.get("addVisit")}</button>
            </div>
        </div>
    </form>

    <br />
    <b>${Messages.get("previousVisits")}</b>
    <table class="table table-striped">
        <tr>
            <th>${Messages.get("date")}</th>
            <th>${Messages.get("description")}</th>
        </tr>
        @for(VisitDto previous : pet.getVisits())
            <tr>
                <td>${previous.getVisitDate().toString()}</td>
                <td>${previous.getDescription()}</td>
            </tr>
        @endfor
    </table>
`)
