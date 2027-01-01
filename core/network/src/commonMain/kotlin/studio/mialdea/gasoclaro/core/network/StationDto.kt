package studio.mialdea.gasoclaro.core.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Every value arrives as text, with decimal commas and blanks for "not sold here". */
@Serializable
internal data class StationsResponse(
    @SerialName("ListaEESSPrecio") val stations: List<StationDto>,
)

@Serializable
internal data class StationDto(
    @SerialName("IDEESS") val id: String = "",
    @SerialName("Rótulo") val brand: String = "",
    @SerialName("Dirección") val address: String = "",
    @SerialName("Municipio") val town: String = "",
    @SerialName("Latitud") val latitude: String = "",
    @SerialName("Longitud (WGS84)") val longitude: String = "",
    @SerialName("Tipo Venta") val saleType: String = "",
    @SerialName("Precio Gasoleo A") val diesel: String = "",
    @SerialName("Precio Gasolina 95 E5") val gasoline95: String = "",
    @SerialName("Precio Gasolina 98 E5") val gasoline98: String = "",
    @SerialName("Precio Gases licuados del petróleo") val lpg: String = "",
)
