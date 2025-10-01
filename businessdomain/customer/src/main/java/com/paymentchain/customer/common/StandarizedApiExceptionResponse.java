/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.paymentchain.customer.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 * @author lfmontesc El esfuerzo por estandarizar los informes de errores de la
 * API REST está respaldado por ITEF (Grupo de Trabajo de Ingeniería de
 * Internet, organización de estándares abiertos) que desarrolla y promueve
 * estándares voluntarios de Internet en la RFC 7807. La RFC 7807 creó un
 * esquema generalizado de gestión de errores compuesto por cinco partes: 1-
 * tipo: un identificador URI que categoriza el error; 2- título: un mensaje
 * breve y legible sobre el error; 3- código: el código de error único; 4-
 * detalle: una explicación legible del error; 5- instancia: un URI que
 * identifica la ocurrencia específica del error. La estandarización es
 * opcional, pero tiene ventajas, ya que se usa para Facebook y Twitter.
 * https://graph.facebook.com/oauth/access_token?
 * https://api.twitter.com/1.1/statuses/update.json?include_entities=true
 */
@Schema(description = "Este modelo se utiliza para devolver errores en RFC 7807, que creó un esquema generalizado de manejo de errores compuesto por cinco partes.")
@NoArgsConstructor
@Data
public class StandarizedApiExceptionResponse {

    @Schema(description = "El identificador uri único que categoriza el error", name = "type",
            requiredMode = Schema.RequiredMode.REQUIRED, example = "/errors/authentication/not-authorized")
    private String type;

    @Schema(description = "Un mensaje breve y legible sobre el error.", name = "title",
            requiredMode = Schema.RequiredMode.REQUIRED, example = "El usuario no tiene autorización.")
    private String title;

    @Schema(description = "El código de error único", name = "code",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "192")
    private String code;

    @Schema(description = "Una explicación legible para humanos del error.", name = "detail",
            requiredMode = Schema.RequiredMode.REQUIRED, example = "El usuario no tiene los permisos de propiedad para acceder"
            + "recurso, por favor póngase en contacto con nosotros https://sotobotero.com")
    private String detail;

    @Schema(description = "Una URI que identifica la ocurrencia específica del error", name = "instance",
            requiredMode = Schema.RequiredMode.REQUIRED, example = "/errors/authentication/not-authorized/01")
    private String instance;

    public StandarizedApiExceptionResponse(String type, String title, String code, String detail, String instance) {
        super();
        this.title = title;
        this.code = code;
        this.detail = detail;
        this.type = type;
        this.instance = instance;
    }

}
