@import uk.anbu.spring.sample.petclinic.dto.PetDto
@import uk.anbu.spring.sample.petclinic.dto.OwnerDto
@import uk.anbu.spring.sample.petclinic.ui.Messages
@import org.springframework.validation.BindingResult
@import java.util.List

@param PetDto petForm
@param OwnerDto owner
@param List<String> types
@param BindingResult bindingResult = null

@template.fragments.layout(activeMenu = "owners", content = @`
    <h2>
        @if(petForm.isNew())
            ${Messages.get("new")}
        @endif
        ${Messages.get("pet")}
    </h2>
    <form class="form-horizontal" method="post">
        <div class="form-group has-feedback">
            <div class="form-group">
                <label class="col-sm-2 control-label">${Messages.get("owner")}</label>
                <div class="col-sm-10">
                    <span>${owner.getFirstName()} ${owner.getLastName()}</span>
                </div>
            </div>
            @template.fragments.inputField(label = Messages.get("name"), name = "name", type = "text", value = petForm.getName(), bindingResult = bindingResult)
            @template.fragments.inputField(label = Messages.get("birthDate"), name = "birthDate", type = "date", value = petForm.getBirthDate() == null ? null : petForm.getBirthDate().toString(), bindingResult = bindingResult)
            @template.fragments.selectField(label = Messages.get("type"), name = "type", items = types, selected = petForm.getType() == null ? null : petForm.getType().code(), bindingResult = bindingResult)
        </div>
        <div class="form-group">
            <div class="col-sm-offset-2 col-sm-10">
                <button class="btn btn-primary" type="submit">${Messages.get(petForm.isNew() ? "addNewPet" : "editPet")}</button>
            </div>
        </div>
    </form>
`)
