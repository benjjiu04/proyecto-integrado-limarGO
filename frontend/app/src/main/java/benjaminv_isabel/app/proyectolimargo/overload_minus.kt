package benjaminv_isabel.app.proyectolimargo

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

//sobrecarga el operador - para poder restar dos sp's.
operator fun TextUnit.minus(other: TextUnit): TextUnit{

  //validacion para que solo se pueda hacer con sp's.
  require(this.isSp)

  return (this.value - other.value).sp
}

//sobrecarga del operador + para la unidad dp.
operator fun Dp.minus(other: TextUnit): Dp {
  return (this.value - other.value).dp
}