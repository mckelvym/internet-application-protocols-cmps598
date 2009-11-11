<?php
//need this for session stuff to work, before <html> tag
//on every page? think so?
session_start();
//require_once('php/facebook.php');
//include_once 'php/lib.php';

echo "<br>";

//got a facebook session key in the url, get it an
//stick it in a hidden textbox so we can post it and 
//their name back to infopage.php
if($_GET["session"] != ""){
  $jsonthing = $_GET["session"];
  $json_a=json_decode($jsonthing,true);
  
  echo "<form method=\"post\" action=\"infopage.php\">";
  //echo "<br>key: ".$json_a["session_key"]."<br>";
  //echo "<br>uid: ".$json_a["uid"]."<br>";
  
  echo "<input type=\"hidden\" name=\"fsessionkey\" value=\"".$json_a["session_key"]."\" /> ";
  //echo "<br>got session<br>";
  //echo "fsession:".$_GET["session"]."<br>";
}

?>

Facebook account information received.<br/><br/>

Enter your Facebook user name: <input type="text" name="fname" /> <br/>
<input value="Add Facebook Account" type="submit" />

<br/>
<br/>
Quit and go <a href="login.php">back to login to change userid.</a>