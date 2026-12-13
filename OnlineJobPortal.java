import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class OnlineJobPortal {
    private static final String PAGE = """
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>LaunchPad | Online Job Portal</title>
<style>
*{box-sizing:border-box}body{margin:0;font-family:Arial,sans-serif;background:#f4f7fc;color:#17213a}
header{background:#111b36;color:white;padding:18px 6%;display:flex;justify-content:space-between;align-items:center}
.logo{font-size:24px;font-weight:bold}.logo span{color:#29d0c5}button{border:0;border-radius:8px;padding:11px 17px;background:#4169e1;color:white;font-weight:bold;cursor:pointer}
.hero{padding:55px 7%;background:linear-gradient(120deg,#111b36,#31538f);color:white}.hero h1{font-size:clamp(32px,5vw,52px);margin:8px 0}.hero p{color:#dce5fa}
.search{display:flex;gap:10px;max-width:760px;margin-top:25px}.search input{flex:1;min-width:0;padding:14px;border:0;border-radius:8px}
main{max-width:1100px;margin:35px auto;padding:0 20px}.heading{display:flex;justify-content:space-between;align-items:center;gap:12px;flex-wrap:wrap}
.jobs{display:grid;grid-template-columns:repeat(2,1fr);gap:16px;margin-top:18px}.job,.panel{background:white;border:1px solid #e3e9f3;border-radius:13px;padding:20px;box-shadow:0 5px 18px #15264a0b}
.job h3{margin:0 0 7px}.muted{color:#68748b;font-size:14px}.tag{display:inline-block;background:#eaf0ff;color:#3154b8;padding:5px 9px;border-radius:20px;font-size:12px;margin:5px 4px 5px 0}
.jobfoot{display:flex;justify-content:space-between;align-items:center;margin-top:14px;gap:10px}.salary{font-weight:bold;color:#243e86}
#applications{display:none;margin-top:25px}.application{padding:12px 0;border-bottom:1px solid #e5eaf2}
.modal{display:none;position:fixed;inset:0;background:#07132dcc;align-items:center;justify-content:center;padding:18px}.dialog{background:white;padding:25px;border-radius:14px;width:min(420px,100%)}
.dialog input{width:100%;padding:12px;margin:7px 0 13px;border:1px solid #d7dfec;border-radius:8px}
.actions{display:flex;gap:10px}.actions button{flex:1}.secondary{background:#e9eef9;color:#243e86}
footer{text-align:center;padding:30px;color:#68748b;font-size:13px}
@media(max-width:650px){.jobs{grid-template-columns:1fr}.search{flex-wrap:wrap}.search input{flex-basis:100%}header{padding:15px 5%}}
</style>
</head>
<body>
<header><div class="logo">Launch<span>Pad</span></div><div><button class="secondary" onclick="showApps()">My Applications</button> <button onclick="openLogin()">Login / Register</button></div></header>
<section class="hero"><small>YOUR CAREER STARTS HERE</small><h1>Find a job that fits your future.</h1><p>Search opportunities, discover your skills match and apply online.</p>
<div class="search"><input id="query" placeholder="Search job title or skill"><input id="place" placeholder="Location"><button onclick="renderJobs()">Search Jobs</button></div></section>
<main><div class="heading"><div><small style="color:#4169e1;font-weight:bold">OPPORTUNITIES</small><h2>Latest Job Openings</h2></div><span class="muted" id="count"></span></div>
<div class="jobs" id="jobs"></div>
<section class="panel" id="applications"><h2>My Applications</h2><div id="appList"></div></section>
</main><footer>LaunchPad Online Job Portal | Java-powered college project</footer>
<div class="modal" id="modal"><div class="dialog"><h2 id="modalTitle">Login / Register</h2><label>Name</label><input id="name" placeholder="Enter your name"><label>Email</label><input id="email" type="email" placeholder="Enter your email"><div class="actions"><button onclick="login()">Continue</button><button class="secondary" onclick="closeLogin()">Cancel</button></div><p class="muted">Demo login for project presentation.</p></div></div>
<script>
const jobs=[
 {id:1,title:"Java Developer",company:"CodeNest Technologies",location:"Chennai",salary:"₹3.5–5 LPA",type:"Full-time",skills:["Java","SQL","OOP"]},
 {id:2,title:"Frontend Developer Intern",company:"PixelWave Studio",location:"Remote",salary:"₹12,000/month",type:"Internship",skills:["HTML","CSS","JavaScript"]},
 {id:3,title:"Python Developer",company:"CloudOrbit Labs",location:"Coimbatore",salary:"₹4–6 LPA",type:"Full-time",skills:["Python","API","Git"]},
 {id:4,title:"Web Developer",company:"BrightBridge Digital",location:"Trichy",salary:"₹3–4 LPA",type:"Full-time",skills:["HTML","CSS","JavaScript"]},
 {id:5,title:"Data Analyst Intern",company:"InsightSpring",location:"Bengaluru",salary:"₹15,000/month",type:"Internship",skills:["Python","SQL","Excel"]},
 {id:6,title:"Software Trainee",company:"NextRoute Software",location:"Madurai",salary:"₹2.8–3.8 LPA",type:"Full-time",skills:["C","Java","Problem solving"]}
];
let currentUser="", applied=[];
function renderJobs(){
 const q=document.getElementById('query').value.toLowerCase(),p=document.getElementById('place').value.toLowerCase();
 const found=jobs.filter(j=>(j.title+" "+j.skills.join(" ")+" "+j.company).toLowerCase().includes(q)&&j.location.toLowerCase().includes(p));
 document.getElementById('count').textContent=found.length+" jobs found";
 document.getElementById('jobs').innerHTML=found.length?found.map(j=>`<article class="job"><h3>${j.title}</h3><p class="muted">${j.company} · ${j.location}</p><p><b>${j.salary}</b> · ${j.type}</p><p>${j.skills.map(s=>`<span class="tag">${s}</span>`).join('')}</p><div class="jobfoot"><span class="salary">${j.location}</span><button onclick="applyJob(${j.id})">Apply Now</button></div></article>`).join(''):'<p class="muted">No jobs found. Try another search.</p>';
}
function openLogin(){document.getElementById('modal').style.display='flex'}
function closeLogin(){document.getElementById('modal').style.display='none'}
function login(){const n=document.getElementById('name').value.trim(),e=document.getElementById('email').value.trim();if(!n||!e.includes('@')){alert('Enter your name and a valid email.');return}currentUser=n;closeLogin();alert('Welcome '+n+'! You can apply for jobs now.')}
function applyJob(id){if(!currentUser){alert('Please login first.');openLogin();return}const j=jobs.find(x=>x.id===id);if(applied.some(x=>x.id===id)){alert('You already applied for this job.');return}applied.push(j);alert('Application submitted for '+j.title);showApps()}
function showApps(){const box=document.getElementById('applications');box.style.display='block';document.getElementById('appList').innerHTML=applied.length?applied.map(j=>`<div class="application"><b>${j.title}</b> — ${j.company}<p class="muted">Application status: Submitted (demo)</p></div>`).join(''):'<p class="muted">No applications yet. Login and apply for a job.</p>';box.scrollIntoView({behavior:'smooth'})}
renderJobs();
</script></body></html>
""";

    public static void main(String[] args) throws IOException {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", OnlineJobPortal::handleHome);
        server.setExecutor(null);
        server.start();
        System.out.println("Online Job Portal is running!");
        System.out.println("Open this link in your browser: http://localhost:" + port);
    }

    private static void handleHome(HttpExchange exchange) throws IOException {
        byte[] response = PAGE.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(200, response.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(response);
        }
    }
}
