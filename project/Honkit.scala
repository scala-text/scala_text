import sbt._
import sbt.io.IO
import mdoc.MdocPlugin.autoImport._
import scala.sys.process.Process

object Honkit extends NpmCliBase {
  val honkitBin = nodeBin / cmd("honkit")

  enum Format(val command: String) {
    case Html extends Format(s"build $bookJsonDir $bookDestDir/_book")
    case Epub extends Format(s"epub  $bookJsonDir $bookDestDir/scala_text.epub")
    case Pdf extends Format(s"pdf  $bookJsonDir $bookDestDir/scala_text.pdf")
  }

  def buildBook(format: Format) = Def.inputTask[Unit] {
    val options = rawStringArg("<honkit command>").parsed
    printRun(Process(s"$honkitBin ${format.command} $options"))
  }

  @transient
  lazy val textHelpHonkit = taskKey[Unit]("help Honkit")
  lazy val textBuildHtml = inputKey[Unit]("build Honkit to html")
  lazy val textBuildEpub = inputKey[Unit]("build Honkit to epub")

  private val mdocTask = mdoc.toTask("")

  val settings = Seq(
    textHelpHonkit := printRun(Process(s"$honkitBin help")),
    textBuildHtml := buildBook(Format.Html).dependsOn(mdocTask).evaluated,
    textBuildEpub := buildBook(Format.Epub).dependsOn(mdocTask).evaluated
  )
}
