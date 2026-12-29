@import uk.anbu.spring.sample.petclinic.dto.OwnerDto
@import uk.anbu.spring.sample.petclinic.ui.Messages
@import org.springframework.validation.BindingResult

@param OwnerDto owner
@param BindingResult bindingResult = null

@template.fragments.layout(activeMenu = "owners", content = @`
    <h2>${Messages.get("findOwners")}</h2>
    <form action="/owners" method="get" class="form-horizontal" id="search-owner-form">
        <div class="form-group">
            <div class="control-group" id="lastNameGroup">
                <label class="col-sm-2 control-label">${Messages.get("lastName")}</label>
                <div class="col-sm-10">
                    <input class="form-control" name="lastName" value="${owner.getLastName()}" size="30" maxlength="80" />
                    @if(bindingResult != null && bindingResult.hasErrors())
                        <span class="help-inline">
                            @for(var error : bindingResult.getAllErrors())
                                <p>${Messages.get(error)}</p>
                            @endfor
                        </span>
                    @endif
                </div>
            </div>
        </div>
        <div class="form-group">
            <div class="col-sm-offset-2 col-sm-10">
                <button type="submit" class="btn btn-primary">${Messages.get("findOwner")}</button>
            </div>
        </div>
        <a class="btn btn-primary" href="/owners/new">${Messages.get("addOwner")}</a>
    </form>
`)
