CREATE DATABASE ESMSProjectdb;

use ESMSProjectdb;

show tables;

select * from Users;

truncate table users;

select * from products;

insert into products (id ,description, image_url,name, price)
values
(101,'High performance laptop','notebook1.jpg','Laptop',150000);
insert into products (id ,description, image_url,name, price)
values
(102,'High performance mobile','Samsung Galaxy S25 Ultra.jpg','Samsung Galaxy S25 Ultra',11100),
(103, 'Good performance headphone', 'Sonyheadphone.jpg', 'Headphone', 5000);

select description from Products;

select image_url from Products;

set sql_safe_updates = 0;

update Products set image_url = '/images/notebook1.jpg' where name ='Laptop';
update Products set image_url = '/images/Samsung Galaxy S25 Ultra.jpg' where name ='Samsung Galaxy S25 Ultra';
update Products set image_url = '/images/Sonyheadphone.jpg' where name ='Headphone';

update Products set image_url = '/images/notebook1.jpg' where id = 101;
update Products set image_url = '/images/Samsung Galaxy S25 Ultra.jpg' where id = 102;

set sql_safe_updates = 1;

select id, name, image_url from products;

delete from bill_items;

delete from bills;

alter table bills modify column total_amount double;

set sql_safe_updates = 1;

select * from Products;
select id, name from products order by id;

set sql_safe_updates = 0;

delete p1 from products p1
inner join products p2
where p1.id > p2.id
and p1.name = p2.name;

set sql_safe_updates = 1;

select id, name from products;
select name, count(*) from products group by name;

select id, name, email from users order by email;

set sql_safe_updates = 0;

delete from users where id not in (
	select min_id from (
		select min(id) as min_id from users group by email
        ) as temp
);

set sql_safe_updates = 1;

select id, name, email from users;
select * from users;

set sql_safe_updates = 0;

update Products set category = 'laptop' where name like '%Laptop%';
update Products set category = 'mobile' where name like '%Samsung%' or name like '%Mobile%';
update Products set category = 'headphone' where name like '%Headphone%' or name like '%Sony%';

set sql_safe_updates = 1;

select id, name, category from products;

select * from products;

select id, name, email, password from users order by id desc limit 5;

select * from password_reset_token;

select name, category from products;

set sql_safe_updates = 0;
-- Laptop product
update products set category = 'Laptop' where name = 'Laptop';
update products set category = 'Laptop' where name = 'Laptop hp';

-- Mobile products
update products set category = 'Mobile' where name = 'Samsung Galaxy S25 Ultra';
update products set category = 'Mobile' where name = 'Apple iPhone 17';

-- Headphone products
 update products set category = 'Headphone' where name = 'Headphone';
 update products set category = 'Headphone' where name = 'JBL Tune 770NC';

set sql_safe_updates = 1;



 










