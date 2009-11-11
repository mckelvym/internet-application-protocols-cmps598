<?php session_start();

// store session data

if(isset($_SESSION['views']))
$_SESSION['views']=$_SESSION['views']+1;
else
$_SESSION['views']=1;
echo "You've seen this page ". $_SESSION['views']. " times in this session";

?>

<html>
<body>


<?php
//retrieve session data
//echo "Pageviews=". $_SESSION['views'];
?>

<form action="infopage.php" method="post">
<br/>
<br/>
Name: <input type="text" name="name" /> <br/>
Pass: <input type="text" name="pass" /> <br/> <br/>
<input value="Login" type="submit" />
</form>


<?php
//echo shell_exec("ls -l");
?>

</body>
</html>