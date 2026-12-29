@import uk.anbu.spring.sample.petclinic.ui.Messages
@import org.springframework.validation.BindingResult

@param String label
@param String name
@param String type
@param String value
@param BindingResult bindingResult
@param String min = null

!{var invalid = bindingResult != null && bindingResult.hasFieldErrors(name);}
<div class="${invalid ? "form-group has-error" : "form-group"}">
    <label class="col-sm-2 control-label" for="${name}">${label}</label>
    <div class="col-sm-10">
        <input class="form-control" type="${type}" id="${name}" name="${name}" value="${value}" min="${min}" />
        @if(invalid)
            <span class="fa fa-remove form-control-feedback" aria-hidden="true"></span>
            <span class="help-inline">
                @for(var error : bindingResult.getFieldErrors(name))
                    ${Messages.get(error)}<br>
                @endfor
            </span>
        @else
            <span class="fa fa-ok form-control-feedback" aria-hidden="true"></span>
        @endif
    </div>
</div>
