<?php
//need this for session stuff to work, before <html> tag
//on every page? think so?
session_start();
if(isset($_SESSION['views']))
  $_SESSION['views']=$_SESSION['views']+1;
else
  $_SESSION['views']=1;
//require_once('php/facebook.php');
//include_once 'php/lib.php';

// This is an alternate way to get session keys, but i think its only temporary?
//$facebook = new Facebook('REDACTED','REDACTED');
//$fb_user = $facebook->require_login();
//$sessionKey = $facebook->api_client->session_key;
//$uid = $fb_user;
//print "Session key: ".$sessionKey."<br/>";
//print "User id: ".$fb_user;
?>

<html>
<head>
<link rel="stylesheet" type="text/css" href="style.css" />
<title>CMPS 598 SocAgg</title>
  <script type="text/javascript">
    function toggleDiv(snval) {
      document.getElementById("divFacebook").style.visibility = "hidden";
      document.getElementById("divTwitter").style.visibility = "hidden"; 
      document.getElementById("divDigg").style.visibility = "hidden";
      document.getElementById("divLiveJournal").style.visibility = "hidden";
      document.getElementById("divLastFM").style.visibility = "hidden";
      if(snval=="0") {
        document.getElementById("divFacebook").style.visibility = "visible";
      }
      if(snval=="1") {
        document.getElementById("divTwitter").style.visibility = "visible"; 
      }
      if(snval=="2") {
        document.getElementById("divDigg").style.visibility = "visible"; 
      } 
      if(snval=="3") {
        document.getElementById("divLiveJournal").style.visibility = "visible"; 
      }
      if(snval=="4") {
        document.getElementById("divLastFM").style.visibility = "visible"; 
      }
    }
  </script>
</head>
<body>

<?php
if($_POST["name"] != "" && $_POST["pass"] != ""){
  $_SESSION['name']=$_POST["name"];
  $_SESSION['pass']=$_POST["pass"];
  if(file_exists($_SESSION['name'].".poop")){}
  else{
    $myFile = $_SESSION['name'].".poop";
    $fh = fopen($myFile, 'a') or die("can't open file");
    $stringData = "User: ".$_SESSION['name']."\n";
    fwrite($fh, $stringData);
    $stringData = "Password: ".$_SESSION['pass']."\n";
    fwrite($fh, $stringData);
    $stringData = "\n";
    fwrite($fh, $stringData);
    fclose($fh);
  }
}

//display the following if someone is logged in
if(isset($_SESSION['name']) && isset($_SESSION['pass'])){
?>

<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Strict//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml" xmlns:fb="http://www.facebook.com/2008/fbml">

<h3>Account Management Page</h3><br/>
<p>You are logged in as: <?php echo $_SESSION['name']; ?><br /><br /></p>

<!--ur facebook session key is: <?$sessionKey?><br /> -->


<form method="post" action="<?php echo $PHP_SELF;?>">
<b>Social Networks:</b><br>
<select size="1" name="snselect" value="0" onchange="javascript:toggleDiv(this.value)">
  <option selected value="0">Facebook</option>
  <option value="1">Twitter</option>
  <option value="2">Digg</option>
  <option value="3">LiveJournal</option>
  <option value="4">LastFM</option>
</select>

<input type="hidden" value="<?php echo $_SESSION['views'];?>" name="sviews" />

<div class="info">
  <div id="divFacebook" class="abs" style="visibility: visible" >
  <b>Facebook:</b><br>
    <a href="http://www.facebook.com/login.php?api_key=REDACTED&connect_display=popup&v=1.0&next=http://www.cacs.louisiana.edu/~mmm4847/facebookname.php&cancel_url=http://www.facebook.com/connect/login_failure.html&fbconnect=true&return_session=true&req_perms=read_stream,publish_stream,offline_access">Add Facebook Account </a><br/><br/>
    <br>
  </div>

  <div id="divTwitter" class="abs" style="visibility: hidden" >
  <b>Twitter:</b><br>
    <table>
      <tr><td>Name: </td><td><input type="text" name="tname" /> </td></tr>
      <tr><td>Pass: </td><td><input type="password" name="tpass" /> </td></tr>
      <tr><td colspan=2><input value="Add Twitter" type="submit" /> </td></tr>
    </table>
  </div>

  <div id="divDigg" class="abs" style="visibility: hidden" >
  <b>Digg:</b><br>
    <table>
      <tr><td>Name: </td><td><input type="text" name="dname" /> </td></tr>
      <tr><td>Pass: </td><td><input type="password" name="dpass" /> </td></tr>
      <tr><td colspan=2><input value="Add Digg" type="submit" /> </td></tr>
    </table>
  </div>
  
  <div id="divLiveJournal" class="abs" style="visibility: hidden" >
  <b>Live Journal:</b><br>
    <table>
      <tr><td>Name: </td><td><input type="text" name="jname" /> </td></tr>
      <tr><td>Pass: </td><td><input type="password" name="jpass" /> </td></tr>
      <tr><td colspan=2><input value="Add LiveJournal" type="submit" /> </td></tr>
    </table>
  </div>
  
  <div id="divLastFM" class="abs" style="visibility: hidden" >
  <b>LastFM:</b><br>
    <table>
      <tr><td>Name: </td><td><input type="text" name="fmname" /> </td></tr>
      <tr><td colspan=2><input value="Add LastFM" type="submit" /> </td></tr>
    </table>
  </div>
  <br><br><br><br><br><br>
</div>

</form>

<?php

/*if($_POST["fname"] != "" && $_POST["fpass"] != ""){
  $myFile = $_SESSION['name'].".poop";
  $fh = fopen($myFile, 'a') or die("can't open file");
  $stringData = "Source: facebook\n";
  fwrite($fh, $stringData);
  $stringData = "User: ".$_SESSION['name']."\n";
  fwrite($fh, $stringData);
  $stringData = "Password: ".$_SESSION['pass']."\n";
  fwrite($fh, $stringData);
  fclose($fh);
}*/

//echo "post views: ".$_POST["sviews"]."<br/>";
//echo "session views: ".strval(intval($_SESSION['views'])-1);
if($_POST["sviews"] == intval($_SESSION['views'])-1){
  if($_POST["tname"] != "" && $_POST["tpass"] != ""){
    $myFile = $_SESSION['name'].".poop";
    $fh = fopen($myFile, 'a') or die("can't open file");
    $stringData = "source:twitter\n";
    fwrite($fh, $stringData);
    $stringData = "user:".$_POST['tname']."\n";
    fwrite($fh, $stringData);
    $stringData = "password:".$_POST['tpass']."\n";
    fwrite($fh, $stringData);
    fclose($fh);
  }

  if($_POST["dname"] != "" && $_POST["dpass"] != ""){
    $myFile = $_SESSION['name'].".poop";
    $fh = fopen($myFile, 'a') or die("can't open file");
    $stringData = "source:digg\n";
    fwrite($fh, $stringData);
    $stringData = "user:".$_POST['dname']."\n";
    fwrite($fh, $stringData);
    $stringData = "password:".$_POST['dpass']."\n";
    fwrite($fh, $stringData);
    fclose($fh);
  }

  if($_POST["jname"] != "" && $_POST["jpass"] != ""){
    $myFile = $_SESSION['name'].".poop";
    $fh = fopen($myFile, 'a') or die("can't open file");
    $stringData = "source:livejournal\n";
    fwrite($fh, $stringData);
    $stringData = "user:".$_POST['jname']."\n";
    fwrite($fh, $stringData);
    $stringData = "password:".$_POST['jpass']."\n";
    fwrite($fh, $stringData);
    fclose($fh);
  }

  if($_POST["fmname"] != ""){ //lastfm doesnt need pass
    $myFile = $_SESSION['name'].".poop";
    $fh = fopen($myFile, 'a') or die("can't open file");
    $stringData = "source:lastfm\n";
    fwrite($fh, $stringData);
    $stringData = "user:".$_POST['fmname']."\n";
    fwrite($fh, $stringData);
    $stringData = "password:\n";
    fwrite($fh, $stringData);
    fclose($fh);
  }

  if($_POST["fsessionkey"] != "" && $_POST["fname"] != ""){
    $myFile = $_SESSION['name'].".poop";
    $fh = fopen($myFile, 'a') or die("can't open file");
    $stringData = "source:facebook\n";
    fwrite($fh, $stringData);
    $stringData = "user:".$_POST["fname"]."\n";
    fwrite($fh, $stringData);
    $stringData = "password:".$_POST["fsessionkey"]."\n"; //$_SESSION['pass']."\n";
    fwrite($fh, $stringData);
    fclose($fh);

  }
}

echo "<br/><b>POOP file contents:</b><br/>";
$handle = @fopen($_SESSION['name'].".poop", "r");
if ($handle) {
    while (!feof($handle)) {
        $buffer = fgets($handle);
        echo $buffer."<br/>";
    }
    fclose($handle);
}
else{
  echo "<b>you have no account info yet!</b><br/><br/>";
}

?>

<?php
}
//display the following if they haven''t logged in
else{
?>

Who are you? Log in first
Go to <a href="login.php">login page</a>


<?php
}
/*
REFERENCE SITES:<br/>
http://www.tizag.com/phpT/examples/formex.php/ <br/>
http://www.tizag.com/phpT/filewrite.php#at <br/>
http://www.w3schools.com/php/php_post.asp#at <br/>
http://php.net/manual/en/ref.filesystem.php <br/>
http://wiki.developers.facebook.com/index.php/Authorization_and_Authentication_for_Desktop_Applications#Prompting_for_Permissions
http://webhole.net/2009/08/31/how-to-read-json-data-with-php/
http://www.facebook.com/login.php?api_key=REDACTED&connect_display=popup&v=1.0&next=http://www.cacs.louisiana.edu/~mmm4847/infopage.php&cancel_url=http://www.facebook.com/connect/login_failure.html&fbconnect=true&return_session=true&req_perms=read_stream,publish_stream,offline_access
*/

?>

<br/>
Go <a href="login.php">back to login to change userid.</a>

<br/><br/>
</body>
</html>


