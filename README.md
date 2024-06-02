A simple service which allows users to manage their favourite recipes. The service has implementation of create, read, update, delete. Also it allows user to filter based on one or more criteria. 

**Technologies and libraries used** : 
	- Spring Boot MVC 
	- Spring Data
	- Global Exception handling 
	- Validation 
	- MongoDB 
	- Mockito 
	- Junit
	- Swagger 
	- JAVA 1.8 
	- Maven, Git

**Design Principle and Pattern used In Project** :
SOLID design pattern is used.
S - Single responsibility principle.  Service and repository having their own responsibility.
O - Open close principle.  Reposirtoy class are open for extension and closed for modifications 
I - Interface Segregation Principle . Separated out interface for Service as well repository
D - Dependency Inversion . Spring  By default following this. Classes should depend upon interfaces or abstract classes instead of concrete classes and functions.

**Database selection thoughts** :
For the given use case what I believe is the application should be highly available and partition tolerance is more important than Consistency. 
A eventual consistency should be good for the use case. So I was aligned to pick Mongo NoSQL database which can be horizontally scaled and data can be sharded which allow data partition. With MongoDB we have flexibility in storing the data without any pre-defined schema. It also provides better pattern search functionality than the SQL database. Also I believe ACID principles are not required for this use case, for this reason I didn't consider SQL DB.
We can think of ElasticSearch as an enhancement for supporting text based search functionality across all the fields. Elastic Search really works great in search case with inverted index. For putting data in elastic search we can have async service with kafka or directly rest api can insert in Elastic search as well .

**Build and Start the application**:

Clone the repository using the git command under a directory: git clone https://github.com/nsubhashkl58/favorite-recipes.git
After cloning successfully execute the following commands:
1. cd favorite-recipes
2. docker pull mongo:latest (if image isn't already downloaded)
3. docker run -d -p 27017:27017 --name localhost mongo:latest (if mongo instance isn't already running on port 27017)
4. mvn clean package -DskipTests (build application before starting the application for the first time)
5. java -jar target/favorite-recipes-0.0.1-SNAPSHOT.jar --logging.level.root=INFO

Note: the above commands can be put together in a .sh file & execute the .sh file 

Once the application starts up successfully you can access the respective below resources:
1. To check the health of the application - http://localhost:8080/api/actuator/health
2. Swagger UI for API documentation & endpoints http://localhost:8080/api/swagger-ui.html

**REST APIs**:
The REST APIs will return proper response code in the case of success or errorneous cases. Following are the HTTP response codes returned from the APIs. 
200 - OK
201 - CREATED
204 - NO_CONTENT
400 - BAD_REQUEST
404 - NOT_FOUND
500 - INTERNAL_SERVER_ERROR

Below are API sample cURL command
**To fetch all recipes or fetch by given filter:** - Supports pagination
curl -X GET "http://localhost:8080/api/v1/recipes?excludeIngredient=salmon&includeIngredient=potatoes&instructions=oven&page=0&servings=2&size=100&type=non-veg" -H "accept: */*"

**To create new recipe:** - Support multiple insertion
curl -X POST "http://localhost:8080/api/v1/recipes" -H "accept: */*" -H "Content-Type: application/json" -d "[ { \"ingredients\": [{ \"name\": \"bread\", \"quantity\": 1 },{ \"name\": \"cheese\", \"quantity\": 1 } ], \"instructions\": \"apply cheese and toast for 2 minutes\", \"preparationTime\": \"1 hour\", \"recipeName\": \"Bread toast\", \"servings\": 1, \"type\": \"veg\" }]"

**To delete given recipe:**
curl -X DELETE "http://localhost:8080/api/v1/recipes/c1d17654-fce4-40ba-b971-4c7473044b95" -H "accept: */*"

**To update given recipe:**
curl -X PUT "http://localhost:8080/api/v1/recipes/9300c4fc-39b3-4d2f-bd34-b62408fd8582" -H "accept: */*" -H "Content-Type: application/json" -d "{\"instructions\": \"marinate with masala, keep in oven for 1 hour\"}"


**Swagger UI Integrated:**
Url to access - http://localhost:8080/api/swagger-ui.html


**Notes: **
MongoDB instance should be running on default port 27017, as mentioned in the properties file.

Few of the enhancement thoughts:
- Authorization 
- User profile management 
- Cache (Memcache or Redis)
- Write APIs with Asynchronous Backend
- Separate data store for read & write
- Code style, formatter checks (Lint)
- Sonar for quality check 
- CI/CD jobs using Jenkins 
- Autonomous promotion of build to sub0prod environment.
